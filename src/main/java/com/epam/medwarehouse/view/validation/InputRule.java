package com.epam.medwarehouse.view.validation;

import java.util.Optional;

/** One check of an input line. */
@FunctionalInterface
public interface InputRule {

    /** Returns a problem description, or empty when the line passes the check. */
    Optional<String> check(String line);
}
