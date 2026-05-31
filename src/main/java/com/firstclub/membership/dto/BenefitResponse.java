package com.firstclub.membership.dto;

import com.firstclub.membership.model.Benefit;

public record BenefitResponse(
        boolean freeDelivery,
        int itemDiscountPercentage,
        boolean exclusiveDeals,
        boolean earlySaleAccess,
        boolean prioritySupport,
        int deliverySpeedRank,
        String couponCode
) {
    public static BenefitResponse from(Benefit benefit) {
        return new BenefitResponse(
                benefit.freeDelivery(),
                benefit.itemDiscountPercentage(),
                benefit.exclusiveDeals(),
                benefit.earlySaleAccess(),
                benefit.prioritySupport(),
                benefit.deliverySpeedRank(),
                benefit.couponCode()
        );
    }
}
