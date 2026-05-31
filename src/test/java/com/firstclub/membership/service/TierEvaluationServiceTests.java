package com.firstclub.membership.service;

import com.firstclub.membership.config.MembershipCatalogSeeder;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.repository.MembershipCatalogRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserActivityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class TierEvaluationServiceTests {

    private UserActivityService activityService;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() throws Exception {
        MembershipCatalogRepository catalogRepository = new MembershipCatalogRepository();
        new MembershipCatalogSeeder(catalogRepository).run();
        MembershipCatalogService catalogService = new MembershipCatalogService(catalogRepository);
        activityService = new UserActivityService(new UserActivityRepository());
        TierEvaluationService tierEvaluationService = new TierEvaluationService(catalogService);
        subscriptionService = new SubscriptionService(catalogService, activityService, tierEvaluationService, new SubscriptionRepository());
    }

    @Test
    void returnsSilverForNewUser() {
        MembershipTier tier = subscriptionService.evaluateEligibleTier("user-1");

        assertThat(tier.code()).isEqualTo("SILVER");
    }

    @Test
    void returnsGoldWhenOrderCountCriteriaMatches() {
        for (int index = 0; index < 5; index++) {
            activityService.recordOrder("user-1", new BigDecimal("100.00"));
        }

        MembershipTier tier = subscriptionService.evaluateEligibleTier("user-1");

        assertThat(tier.code()).isEqualTo("GOLD");
    }

    @Test
    void returnsPlatinumWhenCohortCriteriaMatches() {
        activityService.addCohort("user-1", "vip");

        MembershipTier tier = subscriptionService.evaluateEligibleTier("user-1");

        assertThat(tier.code()).isEqualTo("PLATINUM");
    }
}
