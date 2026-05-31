package com.firstclub.membership.model;

import java.math.BigDecimal;
import java.util.Set;

public record TierCriteria(
        CriteriaMode mode,
        int minMonthlyOrders,
        BigDecimal minMonthlyOrderValue,
        Set<String> eligibleCohorts
) {
    public boolean hasCohortRule() {
        return eligibleCohorts != null && !eligibleCohorts.isEmpty();
    }
}
