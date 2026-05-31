package com.firstclub.membership.service;

import com.firstclub.membership.model.UserActivity;
import com.firstclub.membership.repository.UserActivityRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;

@Service
public class UserActivityService {

    private final UserActivityRepository activityRepository;

    public UserActivityService(UserActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public UserActivity getActivity(String userId) {
        return activityRepository.getOrCreate(normalizeUserId(userId));
    }

    public UserActivity recordOrder(String userId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }

        UserActivity activity = activityRepository.getOrCreate(normalizeUserId(userId));
        activity.recordOrder(amount, YearMonth.now());
        return activity;
    }

    public UserActivity addCohort(String userId, String cohort) {
        String normalizedCohort = normalize(cohort, "cohort").toUpperCase();
        UserActivity activity = activityRepository.getOrCreate(normalizeUserId(userId));
        activity.addCohort(normalizedCohort);
        return activity;
    }

    private String normalizeUserId(String userId) {
        return normalize(userId, "userId");
    }

    private String normalize(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }
}
