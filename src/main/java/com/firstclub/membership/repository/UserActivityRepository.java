package com.firstclub.membership.repository;

import com.firstclub.membership.model.UserActivity;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class UserActivityRepository {

    private final ConcurrentMap<String, UserActivity> activitiesByUserId = new ConcurrentHashMap<>();

    public UserActivity getOrCreate(String userId) {
        return activitiesByUserId.computeIfAbsent(
                userId,
                id -> new UserActivity(id, YearMonth.now(), 0, BigDecimal.ZERO, Set.of())
        );
    }
}
