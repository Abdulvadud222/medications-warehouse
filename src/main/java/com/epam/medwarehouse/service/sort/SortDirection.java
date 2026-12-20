package com.epam.medwarehouse.service.sort;

import com.epam.medwarehouse.util.EnumLookup;

import java.util.Locale;
import java.util.Optional;

/** Ascending or descending order. */
public enum SortDirection {
    ASC, DESC;

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<SortDirection> fromKey(String key) {
        return EnumLookup.find(SortDirection.class, key, SortDirection::key);
    }
}
