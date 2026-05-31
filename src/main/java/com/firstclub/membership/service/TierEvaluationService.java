package com.firstclub.membership.service;

import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.TierCriteria;
import com.firstclub.membership.model.UserActivity;
import org.springframework.stereotype.Service;

import java.util.Comparator;

@Service
public class TierEvaluationService {

    private final MembershipCatalogService catalogService;

    public TierEvaluationService(MembershipCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    public MembershipTier evaluate(UserActivity activity) {
        synchronized (activity) {
            return catalogService.getTiers().stream()
                    .filter(tier -> qualifies(activity, tier.criteria()))
                    .max(Comparator.comparingInt(MembershipTier::rank))
                    .orElseThrow(() -> new IllegalStateException("at least one default tier must be configured"));
        }
    }

    private boolean qualifies(UserActivity activity, TierCriteria criteria) {
        boolean meetsOrderCount = activity.monthlyOrderCount() >= criteria.minMonthlyOrders();
        boolean meetsOrderValue = activity.monthlyOrderValue().compareTo(criteria.minMonthlyOrderValue()) >= 0;
        boolean matchesConfiguredCohort = criteria.hasCohortRule()
                && activity.cohorts().stream().anyMatch(criteria.eligibleCohorts()::contains);

        return switch (criteria.mode()) {
            case ALL -> meetsOrderCount && meetsOrderValue && (!criteria.hasCohortRule() || matchesConfiguredCohort);
            case ANY -> isDefaultTier(criteria)
                    || (criteria.minMonthlyOrders() > 0 && meetsOrderCount)
                    || (criteria.minMonthlyOrderValue().signum() > 0 && meetsOrderValue)
                    || matchesConfiguredCohort;
        };
    }

    private boolean isDefaultTier(TierCriteria criteria) {
        return criteria.minMonthlyOrders() == 0
                && criteria.minMonthlyOrderValue().signum() == 0
                && !criteria.hasCohortRule();
    }
}
