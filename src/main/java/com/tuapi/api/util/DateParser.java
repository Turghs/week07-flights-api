package com.tuapi.api.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class DateParser {
    private static final DateTimeFormatter JAVA_DATE_TO_STRING =
            DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH);
    public static Instant parseInput(String s) {
        if (s == null) throw new IllegalArgumentException("null date");
        try {
            return Instant.parse(s);
        } catch (DateTimeParseException ignore) {}
        try {
            return ZonedDateTime.parse(s, JAVA_DATE_TO_STRING).toInstant();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format: " + s);
        }
    }
    public static String toISO(Instant i) {
        return DateTimeFormatter.ISO_INSTANT.format(i);
    }
}