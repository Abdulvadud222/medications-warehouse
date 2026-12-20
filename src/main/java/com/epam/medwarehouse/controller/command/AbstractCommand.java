package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.argument.Target;
import com.epam.medwarehouse.controller.parse.Arguments;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.sort.SortDirection;
import com.epam.medwarehouse.service.sort.SortField;
import com.epam.medwarehouse.service.sort.SortOrder;

import java.util.Objects;
import java.util.Set;

/** Common parts of the commands: metadata and argument checks. */
abstract class AbstractCommand implements Command {

    static final String SORT = "sort";
    static final String ORDER = "order";
    static final Set<String> SORT_KEYS = Set.of(SORT, ORDER);

    private final String name;
    private final String usage;
    private final String description;

    AbstractCommand(String name, String usage, String description) {
        this.name = Objects.requireNonNull(name, "name");
        this.usage = Objects.requireNonNull(usage, "usage");
        this.description = Objects.requireNonNull(description, "description");
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final String usage() {
        return usage;
    }

    @Override
    public final String description() {
        return description;
    }

    /** Ensures there are at most {@code max} positional values. */
    void requireAtMostPositional(ParsedCommand command, int max) throws InvalidCommandException {
        if (command.positional().size() > max) {
            throw usageError("unexpected value '" + command.positional().get(max) + "'");
        }
    }

    /** Ensures only the allowed named arguments are present. */
    void requireOnlyArguments(Arguments arguments, Set<String> allowed) throws InvalidCommandException {
        for (String key : arguments.keys()) {
            if (!allowed.contains(key)) {
                throw usageError("unknown argument '" + key + "'");
            }
        }
    }

    /** First positional value as a target; {@code all} when absent and {@code required} is false. */
    Target target(ParsedCommand command, boolean required) throws InvalidCommandException {
        if (command.positional().isEmpty()) {
            if (required) {
                throw usageError("a category is required (" + Target.choices() + ")");
            }
            return Target.everything();
        }
        return Target.parse(command.positional().get(0));
    }

    /** Reads {@code sort=<field>} and {@code order=asc|desc}. */
    SortOrder sortOrder(Arguments arguments) throws InvalidCommandException {
        SortField field = SortOrder.DEFAULT.field();
        SortDirection direction = SortDirection.ASC;
        if (arguments.get(SORT).isPresent()) {
            String key = arguments.get(SORT).get();
            field = SortField.fromKey(key).orElseThrow(() -> new InvalidCommandException(
                    "Unknown sort field '" + key + "'. Use one of: " + SortField.keys() + "."));
        }
        if (arguments.get(ORDER).isPresent()) {
            String key = arguments.get(ORDER).get();
            direction = SortDirection.fromKey(key).orElseThrow(() -> new InvalidCommandException(
                    "Unknown order '" + key + "'. Use asc or desc."));
        }
        return new SortOrder(field, direction);
    }

    InvalidCommandException usageError(String problem) {
        return new InvalidCommandException("Invalid '" + name + "' command: " + problem + ". Usage: " + usage);
    }
}
