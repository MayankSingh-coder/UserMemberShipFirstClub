package com.firstclub.membership.dto;

import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.PlanDuration;

import java.math.BigDecimal;

public record PlanResponse(
        String code,
        String displayName,
        PlanDuration duration,
        BigDecimal price
) {
    public static PlanResponse from(MembershipPlan plan) {
        return new PlanResponse(plan.code(), plan.displayName(), plan.duration(), plan.price());
    }
}
