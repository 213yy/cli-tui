package com.cli.core.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 日期范围
 * 使用系统默认时区，与原版 TypeScript (new Date()) 一致
 */
public record DateRange(Instant start, Instant end) {

    private static final ZoneId ZONE = ZoneId.systemDefault();

    public boolean contains(Instant instant) {
        if (instant == null) return false;
        if (start != null && instant.isBefore(start)) return false;
        if (end != null && instant.isAfter(end)) return false;
        return true;
    }

    public static DateRange of(Instant start, Instant end) {
        return new DateRange(start, end);
    }

    public static DateRange of(LocalDate start, LocalDate end) {
        return new DateRange(
            start.atStartOfDay(ZONE).toInstant(),
            end.atStartOfDay(ZONE).toInstant()
        );
    }

    public static DateRange today() {
        LocalDate today = LocalDate.now(ZONE);
        LocalDateTime endOfDay = LocalDateTime.of(today, java.time.LocalTime.of(23, 59, 59, 999_999_999));
        return new DateRange(
            today.atStartOfDay(ZONE).toInstant(),
            endOfDay.atZone(ZONE).toInstant()
        );
    }

    public static DateRange lastDays(int days) {
        LocalDate today = LocalDate.now(ZONE);
        LocalDate startDate = today.minusDays(days);
        LocalDateTime endOfDay = LocalDateTime.of(today, java.time.LocalTime.of(23, 59, 59, 999_999_999));
        return new DateRange(
            startDate.atStartOfDay(ZONE).toInstant(),
            endOfDay.atZone(ZONE).toInstant()
        );
    }

    public static DateRange days(int days) {
        return lastDays(days);
    }

    public static DateRange thisMonth() {
        LocalDate today = LocalDate.now(ZONE);
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDateTime endOfDay = LocalDateTime.of(today, java.time.LocalTime.of(23, 59, 59, 999_999_999));
        return new DateRange(
            firstDay.atStartOfDay(ZONE).toInstant(),
            endOfDay.atZone(ZONE).toInstant()
        );
    }
}
