package com.epam.medwarehouse.controller.parse;

import com.epam.medwarehouse.controller.argument.ValueParser;
import com.epam.medwarehouse.controller.command.InvalidCommandException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/** Named arguments of a command ({@code key=value}), in the order they were given. */
public final class Arguments {

    private static final Pattern KEY = Pattern.compile("[a-z][a-z_]*");

    private final Map<String, String> values;

    private Arguments(Map<String, String> values) {
        this.values = Collections.unmodifiableMap(values);
    }

    public static Arguments empty() {
        return new Arguments(new LinkedHashMap<>());
    }

    /** Builds arguments from {@code key=value} tokens. Keys are case-insensitive. */
    static Arguments fromTokens(Iterable<String> tokens) throws InvalidCommandException {
        Map<String, String> values = new LinkedHashMap<>();
        for (String token : tokens) {
            int separator = token.indexOf('=');
            String key = token.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            String value = token.substring(separator + 1).trim();
            if (!KEY.matcher(key).matches()) {
                throw new InvalidCommandException("'" + token + "' is not a valid argument. Use name=value.");
            }
            if (value.isEmpty()) {
                throw new InvalidCommandException("Argument '" + key + "' has no value. Use " + key + "=<value>.");
            }
            if (values.put(key, value) != null) {
                throw new InvalidCommandException("Argument '" + key + "' is given more than once.");
            }
        }
        return new Arguments(values);
    }

    public Optional<String> get(String key) {
        return Optional.ofNullable(values.get(key));
    }

    /** Parses an optional argument, using the default when it is absent. */
    public <T> T get(String key, ValueParser<T> parser, T defaultValue) throws InvalidCommandException {
        Optional<String> raw = get(key);
        if (raw.isEmpty()) {
            return defaultValue;
        }
        try {
            return parser.parse(raw.get());
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Invalid value for '" + key + "': " + e.getMessage());
        }
    }

    public Set<String> keys() {
        return values.keySet();
    }

    public Map<String, String> asMap() {
        return values;
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    /** Copy without the given keys. */
    public Arguments without(Set<String> keys) {
        Map<String, String> rest = new LinkedHashMap<>(values);
        rest.keySet().removeAll(keys);
        return new Arguments(rest);
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
