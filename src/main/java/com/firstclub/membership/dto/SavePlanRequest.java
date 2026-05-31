package com.firstclub.membership.dto;

import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.PlanDuration;

import java.math.BigDecimal;

public record SavePlanRequest(
        String code,
        String displayName,
        PlanDuration duration,
        BigDecimal price
) {
    public MembershipPlan toDomain() {
        return new MembershipPlan(code, displayName, duration, price);
    }
}
