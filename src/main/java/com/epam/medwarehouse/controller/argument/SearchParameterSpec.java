package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.controller.command.InvalidCommandException;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.criteria.Parameter;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Describes one search argument the user can type: its key, help text, the medication type it
 * applies to and how its value is turned into a {@link Parameter}. The categories the argument is
 * valid for are derived from the target type, so they never need to be listed by hand.
 */
public final class SearchParameterSpec {

    private final String key;
    private final Class<?> target;
    private final String description;
    private final String example;
    private final ValueParser<? extends Parameter<?>> parser;
    private final Set<Category> categories;

    private SearchParameterSpec(String key, Class<?> target, String description, String example,
                                ValueParser<? extends Parameter<?>> parser) {
        this.key = Objects.requireNonNull(key, "key");
        this.target = Objects.requireNonNull(target, "target");
        this.description = Objects.requireNonNull(description, "description");
        this.example = Objects.requireNonNull(example, "example");
        this.parser = Objects.requireNonNull(parser, "parser");
        EnumSet<Category> matching = EnumSet.noneOf(Category.class);
        Arrays.stream(Category.values()).filter(c -> target.isAssignableFrom(c.type())).forEach(matching::add);
        if (matching.isEmpty()) {
            throw new IllegalArgumentException("Parameter '" + key + "' applies to no category");
        }
        this.categories = Collections.unmodifiableSet(matching);
    }

    /**
     * @param key         argument name typed by the user
     * @param target      medication type (class or interface) the parameter checks
     * @param description short help text
     * @param example     example of use, e.g. {@code price=2;10}
     * @param parser      converts the argument value into a parameter
     */
    public static SearchParameterSpec of(String key, Class<?> target, String description, String example,
                                         ValueParser<? extends Parameter<?>> parser) {
        return new SearchParameterSpec(key, target, description, example, parser);
    }

    /** Converts the argument value into a parameter, reporting invalid values to the user. */
    public Parameter<?> parse(String raw) throws InvalidCommandException {
        try {
            return parser.parse(raw);
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Invalid value for '" + key + "': " + e.getMessage());
        }
    }

    public boolean appliesTo(Category category) {
        return categories.contains(category);
    }

    public String key() {
        return key;
    }

    public Class<?> target() {
        return target;
    }

    public String description() {
        return description;
    }

    public String example() {
        return example;
    }

    public Set<Category> categories() {
        return categories;
    }

    /** Comma separated category aliases, or {@code all} when the parameter applies everywhere. */
    public String categoriesText() {
        if (categories.size() == Category.values().length) {
            return "all";
        }
        return categories.stream().map(Category::alias).collect(Collectors.joining(", "));
    }
}
