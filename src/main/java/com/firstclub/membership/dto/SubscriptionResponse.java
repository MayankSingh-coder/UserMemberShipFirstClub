package com.firstclub.membership.dto;

import com.firstclub.membership.model.MembershipSubscription;
import com.firstclub.membership.model.SubscriptionStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionResponse(
        UUID id,
        String userId,
        String planCode,
        String tierCode,
        LocalDate startedOn,
        LocalDate expiresOn,
        SubscriptionStatus status,
        Instant updatedAt
) {
    public static SubscriptionResponse from(MembershipSubscription subscription) {
        synchronized (subscription) {
            return new SubscriptionResponse(
                    subscription.id(),
                    subscription.userId(),
                    subscription.planCode(),
                    subscription.tierCode(),
                    subscription.startedOn(),
                    subscription.expiresOn(),
                    subscription.status(),
                    subscription.updatedAt()
            );
        }
    }
}
