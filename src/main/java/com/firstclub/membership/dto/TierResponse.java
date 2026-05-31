package com.firstclub.membership.dto;

import com.firstclub.membership.model.MembershipTier;

public record TierResponse(
        String code,
        String displayName,
        int rank,
        BenefitResponse benefit,
        TierCriteriaResponse criteria
) {
    public static TierResponse from(MembershipTier tier) {
        return new TierResponse(
                tier.code(),
                tier.displayName(),
                tier.rank(),
                BenefitResponse.from(tier.benefit()),
                TierCriteriaResponse.from(tier.criteria())
        );
    }
}
