package com.epam.medwarehouse.entity;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** Temperature regime a medication has to be kept in. */
public enum StorageCondition {
    ROOM("room", "15..25 C"),
    FRIDGE("fridge", "2..8 C"),
    FROZEN("frozen", "below -15 C");

    private final String code;
    private final String temperatureRange;

    StorageCondition(String code, String temperatureRange) {
        this.code = code;
        this.temperatureRange = temperatureRange;
    }

    public String code() {
        return code;
    }

    public String temperatureRange() {
        return temperatureRange;
    }

    /**
     * Parses a storage condition from its code or constant name, ignoring case.
     *
     * @throws IllegalArgumentException if the text matches no condition
     */
    public static StorageCondition parse(String text) {
        String normalized = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(condition -> condition.code.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown storage condition '" + text + "', expected one of: " + codes()));
    }

    /** Comma separated list of all codes, handy for error and help messages. */
    public static String codes() {
        return Arrays.stream(values()).map(StorageCondition::code).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return code;
    }
}
