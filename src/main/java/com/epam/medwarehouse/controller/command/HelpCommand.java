package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.argument.Target;
import com.epam.medwarehouse.controller.format.TextTable;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.sort.SortField;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/** {@code help}: the menu, generated from the registered commands so it never gets out of date. */
final class HelpCommand extends AbstractCommand {

    private final Supplier<Collection<Command>> commands;

    HelpCommand(Supplier<Collection<Command>> commands) {
        super("help", "help", "show this menu");
        this.commands = Objects.requireNonNull(commands, "commands");
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException {
        requireAtMostPositional(command, 0);
        requireOnlyArguments(command.arguments(), Set.of());
        TextTable table = new TextTable("Command", "Description").maxCellWidth(80);
        commands.get().forEach(c -> table.addRow(c.usage(), c.description()));
        String nl = System.lineSeparator();
        return Response.ok("Available commands:" + nl + table.render() + nl + nl
                + "Categories:  " + Target.choices() + nl
                + "Sort fields: " + SortField.keys(", ") + nl + nl
                + "Examples:" + nl
                + "  find tablets ingredient=paracetamol price=;5" + nl
                + "  find all volume=50;200 rx=no sort=price order=desc" + nl
                + "  find injections storage=fridge" + nl
                + "  list ointments sort=expiry" + nl
                + "  show INJ-001");
    }
}
