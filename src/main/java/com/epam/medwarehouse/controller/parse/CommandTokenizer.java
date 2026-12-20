package com.epam.medwarehouse.controller.parse;

import com.epam.medwarehouse.controller.command.InvalidCommandException;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a command line into tokens separated by whitespace. Text in double quotes is kept
 * together, so {@code name="Vitamin C"} becomes the single token {@code name=Vitamin C}.
 */
public final class CommandTokenizer {

    private static final char QUOTE = '"';

    public List<String> tokenize(String line) throws InvalidCommandException {
        List<String> tokens = new ArrayList<>();
        StringBuilder token = new StringBuilder();
        boolean quoted = false;
        boolean tokenStarted = false;
        for (char c : line.toCharArray()) {
            if (c == QUOTE) {
                quoted = !quoted;
                tokenStarted = true;
            } else if (Character.isWhitespace(c) && !quoted) {
                if (tokenStarted) {
                    tokens.add(token.toString());
                    token.setLength(0);
                    tokenStarted = false;
                }
            } else {
                token.append(c);
                tokenStarted = true;
            }
        }
        if (quoted) {
            throw new InvalidCommandException("A quoted value is not closed. Check the double quotes in your command.");
        }
        if (tokenStarted) {
            tokens.add(token.toString());
        }
        return tokens;
    }
}
