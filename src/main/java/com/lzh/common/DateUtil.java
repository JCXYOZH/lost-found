package com.lzh.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {
    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter DATE_TIME_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private DateUtil() {
    }

    public static LocalDateTime parseForm(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        String normalized = value.trim().replace(' ', 'T');
        try {
            return LocalDateTime.parse(normalized, DATE_TIME_LOCAL);
        } catch (DateTimeParseException ex) {
            try {
                return LocalDateTime.parse(normalized);
            } catch (DateTimeParseException ignored) {
                throw new ServiceException(400, "VALIDATION_ERROR", "时间格式应为 yyyy-MM-dd HH:mm");
            }
        }
    }

    public static LocalDate parseDate(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new ServiceException(400, "VALIDATION_ERROR", "日期格式应为 yyyy-MM-dd");
        }
    }
}
