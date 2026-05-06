package com.cli.core.model;

import java.time.Instant;

/**
 * 时间周期枚举
 */
public enum Period {
    TODAY("Today", 1),
    WEEK("7 Days", 7),
    MONTH("30 Days", 30),
    THIS_MONTH("This Month", 0),
    ALL_TIME("All Time", -1);

    private final String label;
    private final int days;

    Period(String label, int days) {
        this.label = label;
        this.days = days;
    }

    public String label() {
        return label;
    }

    public int days() {
        return days;
    }

    public DateRange toDateRange() {
        if (days < 0) {
            return DateRange.of(Instant.EPOCH, Instant.now());
        }
        if (days == 0) {
            return DateRange.thisMonth();
        }
        return DateRange.lastDays(days);
    }
}
