package com.firstclub.membership.service;

import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.config.MembershipCatalogSeeder;
import com.firstclub.membership.model.MembershipSubscription;
import com.firstclub.membership.model.SubscriptionStatus;
import com.firstclub.membership.model.UserActivity;
import com.firstclub.membership.repository.MembershipCatalogRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserActivityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class MembershipConcurrencyTests {

    private UserActivityService activityService;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() throws Exception {
        MembershipCatalogRepository catalogRepository = new MembershipCatalogRepository();
        new MembershipCatalogSeeder(catalogRepository).run();
        MembershipCatalogService catalogService = new MembershipCatalogService(catalogRepository);
        activityService = new UserActivityService(new UserActivityRepository());
        subscriptionService = new SubscriptionService(
                catalogService,
                activityService,
                new TierEvaluationService(catalogService),
                new SubscriptionRepository()
        );
    }

    @RepeatedTest(10)
    void onlyOneConcurrentSubscriptionSucceedsForSameUser() {
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(10), () -> {
            AtomicInteger successfulSubscriptions = new AtomicInteger();
            AtomicInteger rejectedSubscriptions = new AtomicInteger();

            runConcurrently(100, index -> {
                try {
                    subscriptionService.subscribe("same-user", "MONTHLY", "SILVER");
                    successfulSubscriptions.incrementAndGet();
                } catch (BusinessRuleException exception) {
                    rejectedSubscriptions.incrementAndGet();
                }
            });

            assertThat(successfulSubscriptions).hasValue(1);
            assertThat(rejectedSubscriptions).hasValue(99);
            assertThat(subscriptionService.getCurrentSubscription("same-user").status())
                    .isEqualTo(SubscriptionStatus.ACTIVE);
        });
    }

    @Test
    void concurrentOrdersAreNotLost() {
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(10), () -> {
            runConcurrently(1_000, index -> activityService.recordOrder("high-volume-user", BigDecimal.ONE));

            UserActivity activity = activityService.getActivity("high-volume-user");
            assertThat(activity.monthlyOrderCount()).isEqualTo(1_000);
            assertThat(activity.monthlyOrderValue()).isEqualByComparingTo("1000");
        });
    }

    @Test
    void concurrentReadsAndWritesKeepTierEvaluationStable() {
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(10), () -> {
            runConcurrently(1_000, index -> {
                if (index % 2 == 0) {
                    activityService.recordOrder("tier-user", new BigDecimal("100.00"));
                } else {
                    subscriptionService.evaluateEligibleTier("tier-user");
                }
            });

            assertThat(activityService.getActivity("tier-user").monthlyOrderCount()).isEqualTo(500);
            assertThat(subscriptionService.evaluateEligibleTier("tier-user").code()).isEqualTo("PLATINUM");
        });
    }

    @RepeatedTest(10)
    void cancellationWinsAgainstConcurrentPlanChanges() {
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(10), () -> {
            subscriptionService.subscribe("cancel-user", "MONTHLY", "SILVER");

            runConcurrently(200, index -> {
                try {
                    if (index % 2 == 0) {
                        subscriptionService.cancel("cancel-user");
                    } else {
                        subscriptionService.changePlan("cancel-user", "YEARLY");
                    }
                } catch (BusinessRuleException ignored) {
                    // Once cancellation wins the lock, later mutations are correctly rejected.
                }
            });

            MembershipSubscription subscription = subscriptionService.getCurrentSubscription("cancel-user");
            assertThat(subscription.status()).isEqualTo(SubscriptionStatus.CANCELLED);
        });
    }

    private void runConcurrently(int taskCount, IndexedTask task) throws Exception {
        int threadCount = Math.min(taskCount, 32);
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int index = 0; index < taskCount; index++) {
                int taskIndex = index;
                futures.add(executorService.submit(() -> {
                    ready.countDown();
                    start.await();
                    task.run(taskIndex);
                    return null;
                }));
            }

            ready.await();
            start.countDown();
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            executorService.shutdownNow();
        }
    }

    @FunctionalInterface
    private interface IndexedTask {
        void run(int index) throws Exception;
    }
}
