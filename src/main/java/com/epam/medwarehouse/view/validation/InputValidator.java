package com.epam.medwarehouse.view.validation;

import java.util.List;
import java.util.Optional;

/**
 * Client-side validation: catches obviously malformed input before it reaches the controller and
 * gives the cleaned line (trimmed) to the view.
 */
public final class InputValidator {

    public static final int MAX_LENGTH = 500;

    private final List<InputRule> rules;

    public InputValidator(List<InputRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static InputValidator defaults() {
        return new InputValidator(List.of(
                InputRules.maxLength(MAX_LENGTH),
                InputRules.printable(),
                InputRules.balancedQuotes(),
                InputRules.startsWithCommand()));
    }

    public ValidationResult validate(String line) {
        if (line == null || line.isBlank()) {
            return ValidationResult.blank();
        }
        String cleaned = line.strip();
        for (InputRule rule : rules) {
            Optional<String> problem = rule.check(cleaned);
            if (problem.isPresent()) {
                return ValidationResult.invalid(problem.get());
            }
        }
        return ValidationResult.valid(cleaned);
    }
}
