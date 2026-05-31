package com.firstclub.membership.model;

public record Benefit(
        boolean freeDelivery,
        int itemDiscountPercentage,
        boolean exclusiveDeals,
        boolean earlySaleAccess,
        boolean prioritySupport,
        int deliverySpeedRank,
        String couponCode
) {
}
