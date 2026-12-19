package com.epam.medwarehouse.entity;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Product categories stored in the warehouse. Each category is backed by its own entity class
 * and, in the data access layer, by its own data file.
 */
public enum Category {
    TABLETS("tablets", "Tablet", Tablet.class),
    SYRUPS("syrups", "Syrup", Syrup.class),
    INJECTIONS("injections", "Injection", Injection.class),
    OINTMENTS("ointments", "Ointment", Ointment.class);

    private final String alias;
    private final String displayName;
    private final Class<? extends Medication<?>> type;

    Category(String alias, String displayName, Class<? extends Medication<?>> type) {
        this.alias = alias;
        this.displayName = displayName;
        this.type = type;
    }

    /** Short lowercase name used in commands and configuration keys, e.g. {@code tablets}. */
    public String alias() {
        return alias;
    }

    /** Human readable singular name, e.g. {@code Tablet}. */
    public String displayName() {
        return displayName;
    }

    /** Entity class that describes medications of this category. */
    public Class<? extends Medication<?>> type() {
        return type;
    }

    /**
     * Finds a category by its alias. Singular forms are accepted as well, so both
     * {@code tablets} and {@code tablet} resolve to {@link #TABLETS}.
     */
    public static Optional<Category> fromAlias(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String normalized = text.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(category -> category.alias.equals(normalized)
                        || category.displayName.toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }
}
