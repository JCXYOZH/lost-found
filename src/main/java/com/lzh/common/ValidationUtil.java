package com.lzh.common;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,30}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\- ]{6,30}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public static String required(String value, String fieldName, int maxLength) {
        String trimmed = trim(value);
        if (trimmed == null || trimmed.isEmpty()) {
            throw new ServiceException(400, "VALIDATION_ERROR", fieldName + "不能为空");
        }
        if (trimmed.length() > maxLength) {
            throw new ServiceException(400, "VALIDATION_ERROR", fieldName + "不能超过" + maxLength + "个字符");
        }
        return trimmed;
    }

    public static String optional(String value, int maxLength, String fieldName) {
        String trimmed = trim(value);
        if (trimmed != null && trimmed.isEmpty()) {
            trimmed = null;
        }
        if (trimmed != null && trimmed.length() > maxLength) {
            throw new ServiceException(400, "VALIDATION_ERROR", fieldName + "不能超过" + maxLength + "个字符");
        }
        return trimmed;
    }

    public static void username(String value) {
        if (value == null || !USERNAME.matcher(value).matches()) {
            throw new ServiceException(400, "VALIDATION_ERROR", "用户名须为4-30位字母、数字或下划线");
        }
    }

    public static void password(String value) {
        if (value == null || value.length() < 8 || value.length() > 72
                || !value.matches(".*[A-Za-z].*") || !value.matches(".*[0-9].*")) {
            throw new ServiceException(400, "VALIDATION_ERROR", "密码须为8-72位，且同时包含字母和数字");
        }
    }

    public static String optionalEmail(String value) {
        String normalized = optional(value, 120, "邮箱");
        if (normalized != null && !EMAIL.matcher(normalized).matches()) {
            throw new ServiceException(400, "VALIDATION_ERROR", "邮箱格式不正确");
        }
        return normalized == null ? null : normalized.toLowerCase();
    }

    public static String optionalPhone(String value) {
        String normalized = optional(value, 30, "手机号");
        if (normalized != null && !PHONE.matcher(normalized).matches()) {
            throw new ServiceException(400, "VALIDATION_ERROR", "手机号格式不正确");
        }
        return normalized;
    }

    public static LocalDateTime eventTime(LocalDateTime value) {
        if (value == null) {
            throw new ServiceException(400, "VALIDATION_ERROR", "物品时间不能为空");
        }
        if (value.isAfter(LocalDateTime.now().plusMinutes(10))) {
            throw new ServiceException(400, "VALIDATION_ERROR", "物品时间不能晚于当前时间");
        }
        return value;
    }
}
