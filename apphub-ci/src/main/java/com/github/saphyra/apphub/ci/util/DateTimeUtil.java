package com.github.saphyra.apphub.ci.util;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Component
public class DateTimeUtil {
    private static final String DATE_FORMAT = "%s-%s-%s";
    private static final String TIME_FORMAT = "%s:%s:%s";
    private static final String SHORT_TIME_FORMAT = "%s:%s";

    public LocalTime getCurrentTime() {
        return LocalTime.now(ZoneOffset.UTC);
    }

    public LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    public long toEpochSecond(LocalDateTime localDateTime) {
        return Optional.ofNullable(localDateTime)
            .map(ld -> ld.toEpochSecond(ZoneOffset.UTC))
            .orElse(0L);
    }

    public LocalDate getCurrentDate() {
        return LocalDate.now();
    }

    public long getCurrentTimeEpochMillis() {
        return getCurrentDateTime()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli();
    }

    public String format(LocalDateTime dateTime) {
        return format(dateTime, true);
    }

    public String format(LocalDateTime dateTime, boolean withSeconds) {
        return format(dateTime.toLocalDate()) + " " + (withSeconds ? format(dateTime.toLocalTime()) : formatWithoutSeconds(dateTime.toLocalTime()));
    }

    public String format(LocalDate date) {
        return DATE_FORMAT.formatted(
            date.getYear(),
            Utils.withLeadingZeros(date.getMonthValue(), 2),
            Utils.withLeadingZeros(date.getDayOfMonth(), 2)
        );
    }

    public String format(LocalTime time) {
        return TIME_FORMAT.formatted(
            Utils.withLeadingZeros(time.getHour(), 2),
            Utils.withLeadingZeros(time.getMinute(), 2),
            Utils.withLeadingZeros(time.getSecond(), 2)
        );
    }

    public String formatWithoutSeconds(LocalTime time) {
        return SHORT_TIME_FORMAT.formatted(
            Utils.withLeadingZeros(time.getHour(), 2),
            Utils.withLeadingZeros(time.getMinute(), 2)
        );
    }

    public OffsetDateTime getCurrentOffsetDateTime() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }

    public LocalDateTime parse(String str) {
        return LocalDateTime.parse(str);
    }

    public LocalDateTime epochSecondsToLocalDateTime(long referenceTimestamp) {
        return Instant.ofEpochSecond(referenceTimestamp)
                .atZone(ZoneOffset.UTC)
                .toLocalDateTime();
    }
}
