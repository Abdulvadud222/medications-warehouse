package com.epam.medwarehouse.controller;

import com.epam.medwarehouse.controller.command.Command;
import com.epam.medwarehouse.controller.command.CommandProvider;
import com.epam.medwarehouse.controller.command.InvalidCommandException;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Finds the command for a request, runs it and converts every failure into an error response. */
public class ControllerImpl implements Controller {

    private static final Logger LOGGER = Logger.getLogger(ControllerImpl.class.getName());

    private final CommandProvider commands;

    public ControllerImpl(MedicationService service) {
        this(CommandProvider.defaults(service));
    }

    public ControllerImpl(CommandProvider commands) {
        this.commands = Objects.requireNonNull(commands, "commands");
    }

    @Override
    public Response execute(Request request) {
        if (request == null) {
            return Response.error("Empty request. Type 'help' to see the available commands.");
        }
        try {
            ParsedCommand parsed = ParsedCommand.parse(request.line());
            Command command = commands.find(parsed.name()).orElseThrow(() -> unknown(parsed.name()));
            return command.execute(parsed);
        } catch (InvalidCommandException e) {
            return Response.error(e.getMessage());
        } catch (ServiceException e) {
            LOGGER.log(Level.WARNING, "Service failure while executing '" + request.line() + "'", e);
            return Response.error("The inventory data is not available: " + e.getMessage());
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Unexpected failure while executing '" + request.line() + "'", e);
            return Response.error("Unexpected error while executing the command. The details were written to the log.");
        }
    }

    private InvalidCommandException unknown(String name) {
        String hint = commands.suggest(name).map(s -> " Did you mean '" + s + "'?").orElse("");
        return new InvalidCommandException("Unknown command '" + name + "'." + hint
                + " Type 'help' to see the available commands.");
    }
}
