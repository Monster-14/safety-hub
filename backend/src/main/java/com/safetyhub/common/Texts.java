package com.safetyhub.common;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

public final class Texts {
    private static final Pattern FILE_ID = Pattern.compile("/api/files/(\\d+)");

    private Texts() {
    }

    public static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String like(String keyword) {
        String trimmed = blankToNull(keyword);
        if (trimmed == null) {
            return null;
        }
        return "%" + trimmed.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    public static java.util.Set<Long> fileIds(String markdown) {
        java.util.Set<Long> ids = new java.util.LinkedHashSet<>();
        if (markdown == null) {
            return ids;
        }
        var matcher = FILE_ID.matcher(markdown);
        while (matcher.find()) {
            ids.add(Long.parseLong(matcher.group(1)));
        }
        return ids;
    }
}
