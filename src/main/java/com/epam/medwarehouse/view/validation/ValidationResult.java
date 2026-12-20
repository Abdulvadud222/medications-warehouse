package com.epam.medwarehouse.view.validation;

import java.util.Objects;

/**
 * Outcome of validating one input line.
 *
 * @param line    cleaned line, for valid input
 * @param message problem description, for invalid input
 */
public record ValidationResult(String line, String message) {

    private static final ValidationResult BLANK = new ValidationResult("", null);

    public static ValidationResult valid(String line) {
        return new ValidationResult(Objects.requireNonNull(line, "line"), null);
    }

    public static ValidationResult invalid(String message) {
        return new ValidationResult(null, Objects.requireNonNull(message, "message"));
    }

    /** Result for an empty line, which is simply ignored. */
    public static ValidationResult blank() {
        return BLANK;
    }

    public boolean isValid() {
        return message == null;
    }

    public boolean isBlank() {
        return isValid() && line.isEmpty();
    }
}
