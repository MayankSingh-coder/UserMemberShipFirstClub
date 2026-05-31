package com.firstclub.membership.model;

public record MembershipTier(
        String code,
        String displayName,
        int rank,
        Benefit benefit,
        TierCriteria criteria
) {
}
