package com.firstclub.membership.repository;

import com.firstclub.membership.model.MembershipSubscription;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class SubscriptionRepository {

    private final ConcurrentMap<String, MembershipSubscription> subscriptionsByUserId = new ConcurrentHashMap<>();

    public Optional<MembershipSubscription> findByUserId(String userId) {
        return Optional.ofNullable(subscriptionsByUserId.get(userId));
    }

    public MembershipSubscription save(MembershipSubscription subscription) {
        subscriptionsByUserId.put(subscription.userId(), subscription);
        return subscription;
    }
}
