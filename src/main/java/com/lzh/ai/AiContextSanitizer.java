package com.lzh.ai;

public final class AiContextSanitizer {
    private AiContextSanitizer() {
    }

    public static String sanitize(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String result = value
                .replaceAll("(?i)[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", "[EMAIL]")
                .replaceAll("(?<!\\d)(?:1\\d{10}|\\+?86[- ]?1\\d{10})(?!\\d)", "[PHONE]")
                .replaceAll("(?<!\\d)\\d{17}[\\dXx](?!\\d)", "[ID]")
                .replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", " ")
                .replaceAll("[ \\t]{2,}", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        return result.length() <= maxLength ? result : result.substring(0, maxLength);
    }
}
