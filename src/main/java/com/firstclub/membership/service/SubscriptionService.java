package com.firstclub.membership.service;

import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.exception.NotFoundException;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipSubscription;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.SubscriptionStatus;
import com.firstclub.membership.model.UserActivity;
import com.firstclub.membership.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class SubscriptionService {

    private static final int LOCK_STRIPE_COUNT = 256;

    private final MembershipCatalogService catalogService;
    private final UserActivityService activityService;
    private final TierEvaluationService tierEvaluationService;
    private final SubscriptionRepository subscriptionRepository;
    private final ReentrantLock[] userLocks = createLockStripes();
    private final Clock clock = Clock.systemDefaultZone();

    public SubscriptionService(MembershipCatalogService catalogService, UserActivityService activityService,
                               TierEvaluationService tierEvaluationService,
                               SubscriptionRepository subscriptionRepository) {
        this.catalogService = catalogService;
        this.activityService = activityService;
        this.tierEvaluationService = tierEvaluationService;
        this.subscriptionRepository = subscriptionRepository;
    }

    public MembershipSubscription subscribe(String userId, String planCode, String tierCode) {
        String normalizedUserId = normalize(userId, "userId");
        ReentrantLock lock = lockFor(normalizedUserId);
        lock.lock();
        try {
            MembershipPlan plan = catalogService.requirePlan(planCode);
            MembershipTier tier = catalogService.requireTier(tierCode);
            ensureTierAllowedForUser(normalizedUserId, tier);

            subscriptionRepository.findByUserId(normalizedUserId)
                    .filter(subscription -> subscription.status() == SubscriptionStatus.ACTIVE)
                    .ifPresent(subscription -> {
                        throw new BusinessRuleException("user already has an active subscription");
                    });

            LocalDate startDate = LocalDate.now(clock);
            Instant now = Instant.now(clock);
            MembershipSubscription subscription = new MembershipSubscription(
                    UUID.randomUUID(),
                    normalizedUserId,
                    plan.code(),
                    tier.code(),
                    startDate,
                    startDate.plusMonths(plan.duration().months()),
                    SubscriptionStatus.ACTIVE,
                    now,
                    now
            );
            return subscriptionRepository.save(subscription);
        } finally {
            lock.unlock();
        }
    }

    public MembershipSubscription getCurrentSubscription(String userId) {
        String normalizedUserId = normalize(userId, "userId");
        ReentrantLock lock = lockFor(normalizedUserId);
        lock.lock();
        try {
            return loadAndRefreshSubscription(normalizedUserId);
        } finally {
            lock.unlock();
        }
    }

    private MembershipSubscription loadAndRefreshSubscription(String normalizedUserId) {
        MembershipSubscription subscription = subscriptionRepository.findByUserId(normalizedUserId)
                .orElseThrow(() -> new NotFoundException("subscription not found for user: " + normalizedUserId));

        if (subscription.status() == SubscriptionStatus.ACTIVE && subscription.expiresOn().isBefore(LocalDate.now(clock))) {
            subscription.expire();
        }

        return subscription;
    }

    public MembershipSubscription changePlan(String userId, String planCode) {
        String normalizedUserId = normalize(userId, "userId");
        ReentrantLock lock = lockFor(normalizedUserId);
        lock.lock();
        try {
            MembershipSubscription subscription = requireActiveSubscription(normalizedUserId);
            MembershipPlan plan = catalogService.requirePlan(planCode);
            subscription.changePlan(plan.code(), LocalDate.now(clock).plusMonths(plan.duration().months()));
            return subscription;
        } finally {
            lock.unlock();
        }
    }

    public MembershipSubscription changeTier(String userId, String tierCode) {
        String normalizedUserId = normalize(userId, "userId");
        ReentrantLock lock = lockFor(normalizedUserId);
        lock.lock();
        try {
            MembershipSubscription subscription = requireActiveSubscription(normalizedUserId);
            MembershipTier tier = catalogService.requireTier(tierCode);
            ensureTierAllowedForUser(normalizedUserId, tier);
            subscription.changeTier(tier.code());
            return subscription;
        } finally {
            lock.unlock();
        }
    }

    public MembershipSubscription upgradeTier(String userId, String tierCode) {
        return changeTierWithExpectedDirection(userId, tierCode, true);
    }

    public MembershipSubscription downgradeTier(String userId, String tierCode) {
        return changeTierWithExpectedDirection(userId, tierCode, false);
    }

    public MembershipSubscription cancel(String userId) {
        String normalizedUserId = normalize(userId, "userId");
        ReentrantLock lock = lockFor(normalizedUserId);
        lock.lock();
        try {
            MembershipSubscription subscription = requireActiveSubscription(normalizedUserId);
            subscription.cancel();
            return subscription;
        } finally {
            lock.unlock();
        }
    }

    public MembershipTier evaluateEligibleTier(String userId) {
        return tierEvaluationService.evaluate(activityService.getActivity(userId));
    }

    private MembershipSubscription requireActiveSubscription(String userId) {
        MembershipSubscription subscription = loadAndRefreshSubscription(userId);
        if (subscription.status() != SubscriptionStatus.ACTIVE) {
            throw new BusinessRuleException("subscription is not active");
        }
        return subscription;
    }

    private void ensureTierAllowedForUser(String userId, MembershipTier requestedTier) {
        MembershipTier eligibleTier = evaluateEligibleTier(userId);
        if (requestedTier.rank() > eligibleTier.rank()) {
            throw new BusinessRuleException(
                    "user is eligible only up to " + eligibleTier.code() + ", requested " + requestedTier.code()
            );
        }
    }

    private MembershipSubscription changeTierWithExpectedDirection(String userId, String tierCode, boolean upgrade) {
        String normalizedUserId = normalize(userId, "userId");
        ReentrantLock lock = lockFor(normalizedUserId);
        lock.lock();
        try {
            MembershipSubscription subscription = requireActiveSubscription(normalizedUserId);
            MembershipTier currentTier = catalogService.requireTier(subscription.tierCode());
            MembershipTier requestedTier = catalogService.requireTier(tierCode);
            boolean validDirection = upgrade
                    ? requestedTier.rank() > currentTier.rank()
                    : requestedTier.rank() < currentTier.rank();

            if (!validDirection) {
                throw new BusinessRuleException(upgrade
                        ? "requested tier must be higher than current tier"
                        : "requested tier must be lower than current tier");
            }

            ensureTierAllowedForUser(normalizedUserId, requestedTier);
            subscription.changeTier(requestedTier.code());
            return subscription;
        } finally {
            lock.unlock();
        }
    }

    private ReentrantLock lockFor(String userId) {
        return userLocks[Math.floorMod(userId.hashCode(), userLocks.length)];
    }

    private ReentrantLock[] createLockStripes() {
        ReentrantLock[] locks = new ReentrantLock[LOCK_STRIPE_COUNT];
        for (int index = 0; index < locks.length; index++) {
            locks[index] = new ReentrantLock();
        }
        return locks;
    }

    private String normalize(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }
}
