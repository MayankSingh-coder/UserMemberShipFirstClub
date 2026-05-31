package com.firstclub.membership.model;

import java.math.BigDecimal;

public record MembershipPlan(
        String code,
        String displayName,
        PlanDuration duration,
        BigDecimal price
) {
}
