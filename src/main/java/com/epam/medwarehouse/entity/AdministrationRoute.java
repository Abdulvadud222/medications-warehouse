package com.epam.medwarehouse.entity;

import com.epam.medwarehouse.util.EnumLookup;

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
        return EnumLookup.find(AdministrationRoute.class, text, AdministrationRoute::code,
                        AdministrationRoute::description)
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown administration route '" + text + "', expected one of: " + codes()));
    }

    public static String codes() {
        return EnumLookup.join(AdministrationRoute.class, AdministrationRoute::code, ", ");
    }

    @Override
    public String toString() {
        return code;
    }
}
