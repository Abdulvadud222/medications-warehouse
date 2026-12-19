package com.epam.medwarehouse.dao.csv;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * One data line of a CSV file whose values are addressed by column name. Conversion methods report
 * bad values with the column name, so the user can find and fix the mistake in the file.
 */
public final class CsvRecord {

    private final Map<String, Integer> columns;
    private final List<String> values;

    CsvRecord(Map<String, Integer> columns, List<String> values) {
        this.columns = Objects.requireNonNull(columns, "columns");
        this.values = List.copyOf(values);
    }

    /** Non-blank text value. */
    public String text(String column) {
        String value = raw(column);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("column '" + column + "' must not be empty");
        }
        return value;
    }

    public int integer(String column) {
        return value(column, Integer::parseInt, "an integer number");
    }

    public BigDecimal decimal(String column) {
        return value(column, BigDecimal::new, "a decimal number");
    }

    /** Date in ISO format, e.g. {@code 2027-05-31}. */
    public LocalDate date(String column) {
        return value(column, LocalDate::parse, "a date in yyyy-MM-dd format");
    }

    /** Boolean written as {@code yes/no} or {@code true/false}, ignoring case. */
    public boolean flag(String column) {
        return value(column, CsvRecord::parseFlag, "yes or no");
    }

    /** Converts the value with a custom parser that throws {@link IllegalArgumentException} on bad input. */
    public <T> T value(String column, Function<String, T> parser) {
        try {
            return parser.apply(text(column));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("column '" + column + "': " + e.getMessage(), e);
        }
    }

    private <T> T value(String column, Function<String, T> parser, String expected) {
        String value = text(column);
        try {
            return parser.apply(value);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalArgumentException("column '" + column + "': '" + value + "' is not " + expected, e);
        }
    }

    private String raw(String column) {
        Integer index = columns.get(column);
        if (index == null) {
            throw new IllegalStateException("unknown column '" + column + "'");
        }
        return values.get(index);
    }

    private static boolean parseFlag(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "yes", "true" -> true;
            case "no", "false" -> false;
            default -> throw new IllegalArgumentException(value);
        };
    }
}
