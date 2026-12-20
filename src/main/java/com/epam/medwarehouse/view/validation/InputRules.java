package com.epam.medwarehouse.view.validation;

import java.util.Optional;
import java.util.regex.Pattern;

/** The input rules used by the views. */
public final class InputRules {

    private static final Pattern COMMAND_WORD = Pattern.compile("[A-Za-z]+(\\s.*)?", Pattern.DOTALL);

    private InputRules() {
    }

    /** Lines longer than the limit are rejected, protecting the application from garbage input. */
    public static InputRule maxLength(int limit) {
        return line -> line.length() > limit
                ? Optional.of("the command is too long (" + line.length() + " characters, at most " + limit + " allowed)")
                : Optional.empty();
    }

    /** Control characters (other than tabs) are not allowed. */
    public static InputRule printable() {
        return line -> line.chars().anyMatch(c -> Character.isISOControl(c) && c != '\t')
                ? Optional.of("the command contains non-printable characters")
                : Optional.empty();
    }

    /** Every opening double quote must be closed. */
    public static InputRule balancedQuotes() {
        return line -> line.chars().filter(c -> c == '"').count() % 2 != 0
                ? Optional.of("a double quote is not closed")
                : Optional.empty();
    }

    /** A command line must start with the command word, e.g. {@code find}. */
    public static InputRule startsWithCommand() {
        return line -> COMMAND_WORD.matcher(line).matches()
                ? Optional.empty()
                : Optional.of("a command must start with a command word such as 'find' or 'help'");
    }
}
