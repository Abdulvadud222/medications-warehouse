package com.epam.medwarehouse.view.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputValidatorTest {

    private final InputValidator validator = InputValidator.defaults();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void blankLinesAreIgnored(String line) {
        assertTrue(validator.validate(line).isBlank());
    }

    @Test
    void validLinesAreTrimmed() {
        ValidationResult result = validator.validate("  find all name=\"vitamin c\"  ");
        assertTrue(result.isValid());
        assertFalse(result.isBlank());
        assertEquals("find all name=\"vitamin c\"", result.line());
    }

    @ParameterizedTest
    @ValueSource(strings = {"find all name=\"open", "123", "=find", "\"find\"", "find\u0007all", "-help"})
    void malformedLinesAreRejected(String line) {
        ValidationResult result = validator.validate(line);
        assertFalse(result.isValid());
        assertFalse(result.message().isBlank());
    }

    @Test
    void overlyLongLinesAreRejected() {
        assertFalse(validator.validate("find " + "x".repeat(InputValidator.MAX_LENGTH)).isValid());
        assertTrue(validator.validate("f" + " ".repeat(InputValidator.MAX_LENGTH - 2) + "x").isValid());
    }

    @Test
    void tabsAreAllowed() {
        assertTrue(validator.validate("find\ttablets").isValid());
    }
}
