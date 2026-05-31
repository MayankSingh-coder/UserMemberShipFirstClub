package com.firstclub.membership.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;

public class UserActivity {

    private final String userId;
    private YearMonth activeMonth;
    private int monthlyOrderCount;
    private BigDecimal monthlyOrderValue;
    private final Set<String> cohorts;

    public UserActivity(String userId, YearMonth activeMonth, int monthlyOrderCount, BigDecimal monthlyOrderValue,
                        Set<String> cohorts) {
        this.userId = userId;
        this.activeMonth = activeMonth;
        this.monthlyOrderCount = monthlyOrderCount;
        this.monthlyOrderValue = monthlyOrderValue;
        this.cohorts = new HashSet<>(cohorts);
    }

    public synchronized String userId() {
        return userId;
    }

    public synchronized YearMonth activeMonth() {
        return activeMonth;
    }

    public synchronized int monthlyOrderCount() {
        return monthlyOrderCount;
    }

    public synchronized BigDecimal monthlyOrderValue() {
        return monthlyOrderValue;
    }

    public synchronized Set<String> cohorts() {
        return Set.copyOf(cohorts);
    }

    public synchronized void recordOrder(BigDecimal orderValue, YearMonth orderMonth) {
        if (!activeMonth.equals(orderMonth)) {
            this.activeMonth = orderMonth;
            this.monthlyOrderCount = 0;
            this.monthlyOrderValue = BigDecimal.ZERO;
        }

        this.monthlyOrderCount++;
        this.monthlyOrderValue = this.monthlyOrderValue.add(orderValue);
    }

    public synchronized void addCohort(String cohort) {
        cohorts.add(cohort);
    }
}
