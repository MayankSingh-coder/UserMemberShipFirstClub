package com.firstclub.membership.dto;

import com.firstclub.membership.model.CriteriaMode;
import com.firstclub.membership.model.TierCriteria;

import java.math.BigDecimal;
import java.util.Set;

public record TierCriteriaResponse(
        CriteriaMode mode,
        int minMonthlyOrders,
        BigDecimal minMonthlyOrderValue,
        Set<String> eligibleCohorts
) {
    public static TierCriteriaResponse from(TierCriteria criteria) {
        return new TierCriteriaResponse(
                criteria.mode(),
                criteria.minMonthlyOrders(),
                criteria.minMonthlyOrderValue(),
                criteria.eligibleCohorts()
        );
    }
}
