package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.controller.command.InvalidCommandException;
import com.epam.medwarehouse.entity.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Categories a command works on: one named category or {@code all} of them.
 *
 * @param categories the selected categories
 * @param all        {@code true} when the user typed {@code all}
 */
public record Target(Set<Category> categories, boolean all) {

    public static final String ALL = "all";

    public Target {
        Objects.requireNonNull(categories, "categories");
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("target must contain at least one category");
        }
        categories = Collections.unmodifiableSet(EnumSet.copyOf(categories));
    }

    public static Target everything() {
        return new Target(EnumSet.allOf(Category.class), true);
    }

    public static Target of(Category category) {
        return new Target(EnumSet.of(category), false);
    }

    /** Parses {@code all} or a category alias such as {@code tablets} / {@code tablet}. */
    public static Target parse(String text) throws InvalidCommandException {
        if (ALL.equals(text.toLowerCase(Locale.ROOT))) {
            return everything();
        }
        return Category.fromAlias(text).map(Target::of).orElseThrow(() -> new InvalidCommandException(
                "Unknown category '" + text + "'. Use one of: " + choices() + "."));
    }

    /** Valid target words for help and error messages. */
    public static String choices() {
        return Arrays.stream(Category.values()).map(Category::alias).collect(Collectors.joining(", ")) + ", " + ALL;
    }

    /** The single selected category; only meaningful when {@link #all()} is {@code false}. */
    public Category single() {
        return categories.iterator().next();
    }
}
