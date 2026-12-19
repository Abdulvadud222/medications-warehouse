package com.epam.medwarehouse.service.sort;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Ascending or descending order. */
public enum SortDirection {
    ASC, DESC;

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<SortDirection> fromKey(String key) {
        if (key == null) {
            return Optional.empty();
        }
        String normalized = key.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(direction -> direction.key().equals(normalized)).findFirst();
    }
}
