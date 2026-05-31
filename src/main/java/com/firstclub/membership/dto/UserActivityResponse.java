package com.firstclub.membership.dto;

import com.firstclub.membership.model.UserActivity;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Set;

public record UserActivityResponse(
        String userId,
        YearMonth activeMonth,
        int monthlyOrderCount,
        BigDecimal monthlyOrderValue,
        Set<String> cohorts
) {
    public static UserActivityResponse from(UserActivity activity) {
        synchronized (activity) {
            return new UserActivityResponse(
                    activity.userId(),
                    activity.activeMonth(),
                    activity.monthlyOrderCount(),
                    activity.monthlyOrderValue(),
                    activity.cohorts()
            );
        }
    }
}
