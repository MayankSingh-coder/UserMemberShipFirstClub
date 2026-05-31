package com.firstclub.membership.dto;

import com.firstclub.membership.model.Benefit;
import com.firstclub.membership.model.CriteriaMode;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.TierCriteria;

import java.math.BigDecimal;
import java.util.Set;

public record SaveTierRequest(
        String code,
        String displayName,
        int rank,
        BenefitRequest benefit,
        TierCriteriaRequest criteria
) {
    public MembershipTier toDomain() {
        if (benefit == null || criteria == null) {
            throw new IllegalArgumentException("tier benefit and criteria are required");
        }
        return new MembershipTier(code, displayName, rank, benefit.toDomain(), criteria.toDomain());
    }

    public record BenefitRequest(
            boolean freeDelivery,
            int itemDiscountPercentage,
            boolean exclusiveDeals,
            boolean earlySaleAccess,
            boolean prioritySupport,
            int deliverySpeedRank,
            String couponCode
    ) {
        public Benefit toDomain() {
            return new Benefit(
                    freeDelivery,
                    itemDiscountPercentage,
                    exclusiveDeals,
                    earlySaleAccess,
                    prioritySupport,
                    deliverySpeedRank,
                    couponCode
            );
        }
    }

    public record TierCriteriaRequest(
            CriteriaMode mode,
            int minMonthlyOrders,
            BigDecimal minMonthlyOrderValue,
            Set<String> eligibleCohorts
    ) {
        public TierCriteria toDomain() {
            if (mode == null || minMonthlyOrderValue == null) {
                throw new IllegalArgumentException("criteria mode and monthly order value are required");
            }
            return new TierCriteria(
                    mode,
                    minMonthlyOrders,
                    minMonthlyOrderValue,
                    eligibleCohorts == null ? Set.of() : Set.copyOf(eligibleCohorts)
            );
        }
    }
}
