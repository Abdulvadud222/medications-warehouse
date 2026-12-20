package com.epam.medwarehouse.util;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Finds enum constants by the words users type, ignoring case and surrounding spaces. Shared by
 * every enum that is parsed from user input or data files.
 */
public final class EnumLookup {

    private EnumLookup() {
    }

    /** Returns the constant whose name equals the text, ignoring case. */
    public static <E extends Enum<E>> Optional<E> find(Class<E> type, String text, Function<E, String> name) {
        return find(type, text, List.of(name));
    }

    /** Returns the constant whose name or alternative name equals the text, ignoring case. */
    public static <E extends Enum<E>> Optional<E> find(Class<E> type, String text, Function<E, String> name,
                                                       Function<E, String> alternativeName) {
        return find(type, text, List.of(name, alternativeName));
    }

    private static <E extends Enum<E>> Optional<E> find(Class<E> type, String text, List<Function<E, String>> names) {
        if (text == null) {
            return Optional.empty();
        }
        String normalized = text.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> names.stream()
                        .anyMatch(name -> name.apply(constant).toLowerCase(Locale.ROOT).equals(normalized)))
                .findFirst();
    }

    /** Joins the given name of every constant, e.g. {@code room, fridge, frozen}. */
    public static <E extends Enum<E>> String join(Class<E> type, Function<E, String> name, String delimiter) {
        return Arrays.stream(type.getEnumConstants()).map(name).collect(Collectors.joining(delimiter));
    }
}
