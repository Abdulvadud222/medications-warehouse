package com.epam.medwarehouse.controller.parse;

import com.epam.medwarehouse.controller.command.InvalidCommandException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * A command line split into the command name, positional values and named arguments:
 * {@code find tablets name=para} has name {@code find}, positional {@code [tablets]} and argument
 * {@code name=para}.
 *
 * @param name       lowercase command name
 * @param positional values without {@code =}
 * @param arguments  {@code key=value} pairs
 */
public record ParsedCommand(String name, List<String> positional, Arguments arguments) {

    private static final CommandTokenizer TOKENIZER = new CommandTokenizer();

    public ParsedCommand {
        Objects.requireNonNull(name, "name");
        positional = List.copyOf(positional);
        Objects.requireNonNull(arguments, "arguments");
    }

    public static ParsedCommand parse(String line) throws InvalidCommandException {
        List<String> tokens = TOKENIZER.tokenize(line);
        if (tokens.isEmpty()) {
            throw new InvalidCommandException("Empty command. Type 'help' to see the available commands.");
        }
        List<String> positional = new ArrayList<>();
        List<String> named = new ArrayList<>();
        for (String token : tokens.subList(1, tokens.size())) {
            if (token.indexOf('=') > 0) {
                named.add(token);
            } else if (token.startsWith("=")) {
                throw new InvalidCommandException("'" + token + "' has no argument name. Use name=value.");
            } else {
                positional.add(token);
            }
        }
        return new ParsedCommand(tokens.get(0).toLowerCase(Locale.ROOT), positional, Arguments.fromTokens(named));
    }
}
