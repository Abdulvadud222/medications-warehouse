package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.parse.ParsedCommand;

import java.util.Set;

/** {@code exit}: stops the application. */
final class ExitCommand extends AbstractCommand {

    ExitCommand() {
        super("exit", "exit", "close the application");
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException {
        requireAtMostPositional(command, 0);
        requireOnlyArguments(command.arguments(), Set.of());
        return Response.exit("Goodbye!");
    }
}
