package com.firstclub.membership.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class MembershipSubscription {

    private final UUID id;
    private final String userId;
    private String planCode;
    private String tierCode;
    private final LocalDate startedOn;
    private LocalDate expiresOn;
    private SubscriptionStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public MembershipSubscription(UUID id, String userId, String planCode, String tierCode, LocalDate startedOn,
                                  LocalDate expiresOn, SubscriptionStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.planCode = planCode;
        this.tierCode = tierCode;
        this.startedOn = startedOn;
        this.expiresOn = expiresOn;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public synchronized UUID id() {
        return id;
    }

    public synchronized String userId() {
        return userId;
    }

    public synchronized String planCode() {
        return planCode;
    }

    public synchronized String tierCode() {
        return tierCode;
    }

    public synchronized LocalDate startedOn() {
        return startedOn;
    }

    public synchronized LocalDate expiresOn() {
        return expiresOn;
    }

    public synchronized SubscriptionStatus status() {
        return status;
    }

    public synchronized Instant createdAt() {
        return createdAt;
    }

    public synchronized Instant updatedAt() {
        return updatedAt;
    }

    public synchronized void changePlan(String planCode, LocalDate expiresOn) {
        this.planCode = planCode;
        this.expiresOn = expiresOn;
        touch();
    }

    public synchronized void changeTier(String tierCode) {
        this.tierCode = tierCode;
        touch();
    }

    public synchronized void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
        touch();
    }

    public synchronized void expire() {
        this.status = SubscriptionStatus.EXPIRED;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }
}
