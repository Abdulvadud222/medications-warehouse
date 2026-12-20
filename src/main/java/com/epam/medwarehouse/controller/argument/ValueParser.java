package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.entity.criteria.Range;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.function.Function;

/**
 * Turns the text of a command argument into a value, validating it on the way. Parsers are small
 * composable objects: {@code range(decimal()).map(PriceParameter::new)} reads {@code 2;10} into a
 * price parameter.
 *
 * @param <T> type of the parsed value
 */
@FunctionalInterface
public interface ValueParser<T> {

    /**
     * @throws IllegalArgumentException with a message for the user when the text is invalid
     */
    T parse(String raw);

    /** Parser that converts the result of this one. */
    default <R> ValueParser<R> map(Function<? super T, ? extends R> mapper) {
        return raw -> mapper.apply(parse(raw));
    }

    /** Non-blank text, trimmed. */
    static ValueParser<String> text() {
        return raw -> {
            if (raw == null || raw.isBlank()) {
                throw new IllegalArgumentException("value must not be empty");
            }
            return raw.trim();
        };
    }

    static ValueParser<Integer> integer() {
        return raw -> {
            try {
                return Integer.parseInt(raw.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + raw + "' is not a whole number");
            }
        };
    }

    /** Whole number within {@code [min, max]}. */
    static ValueParser<Integer> integerBetween(int min, int max) {
        return integer().map(value -> {
            if (value < min || value > max) {
                throw new IllegalArgumentException("must be between " + min + " and " + max + ", but was " + value);
            }
            return value;
        });
    }

    static ValueParser<BigDecimal> decimal() {
        return raw -> {
            try {
                return new BigDecimal(raw.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + raw + "' is not a number");
            }
        };
    }

    /** ISO date such as {@code 2027-06-30}. */
    static ValueParser<LocalDate> date() {
        return raw -> {
            try {
                return LocalDate.parse(raw.trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("'" + raw + "' is not a valid date in yyyy-MM-dd format");
            }
        };
    }

    /** {@code yes/no}, {@code y/n} or {@code true/false}, ignoring case. */
    static ValueParser<Boolean> bool() {
        return raw -> switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "yes", "y", "true" -> true;
            case "no", "n", "false" -> false;
            default -> throw new IllegalArgumentException("'" + raw + "' is not yes or no");
        };
    }

    /**
     * Range written as {@code min;max}, {@code min;} (at least), {@code ;max} (at most) or a single
     * value (exactly).
     */
    static <T extends Comparable<? super T>> ValueParser<Range<T>> range(ValueParser<T> bound) {
        return raw -> {
            String text = raw.trim();
            int separator = text.indexOf(';');
            if (separator < 0) {
                return Range.exactly(bound.parse(text));
            }
            if (text.indexOf(';', separator + 1) >= 0) {
                throw new IllegalArgumentException("'" + raw + "' is not a range; use min;max, min; or ;max");
            }
            String from = text.substring(0, separator).trim();
            String to = text.substring(separator + 1).trim();
            if (from.isEmpty() && to.isEmpty()) {
                throw new IllegalArgumentException("a range needs at least one bound; use min;max, min; or ;max");
            }
            return new Range<>(from.isEmpty() ? null : bound.parse(from), to.isEmpty() ? null : bound.parse(to));
        };
    }
}
