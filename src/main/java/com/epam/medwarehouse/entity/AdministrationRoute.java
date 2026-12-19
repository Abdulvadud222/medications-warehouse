package com.epam.medwarehouse.entity;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** The way an injection is administered. */
public enum AdministrationRoute {
    INTRAVENOUS("IV", "intravenous"),
    INTRAMUSCULAR("IM", "intramuscular"),
    SUBCUTANEOUS("SC", "subcutaneous");

    private final String code;
    private final String description;

    AdministrationRoute(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String code() {
        return code;
    }

    public String description() {
        return description;
    }

    /**
     * Parses a route from its short code ({@code IM}) or full name ({@code intramuscular}), ignoring case.
     *
     * @throws IllegalArgumentException if the text matches no route
     */
    public static AdministrationRoute parse(String text) {
        String normalized = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(route -> route.code.toLowerCase(Locale.ROOT).equals(normalized)
                        || route.description.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown administration route '" + text + "', expected one of: " + codes()));
    }

    public static String codes() {
        return Arrays.stream(values()).map(AdministrationRoute::code).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return code;
    }
}
