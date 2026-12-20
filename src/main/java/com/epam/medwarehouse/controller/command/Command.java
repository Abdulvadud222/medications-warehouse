package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.ServiceException;

/** One action the user can request (Command pattern). */
public interface Command {

    /** Word that starts the command line, e.g. {@code find}. */
    String name();

    /** Syntax shown in the menu, e.g. {@code show <id>}. */
    String usage();

    /** One-line explanation shown in the menu. */
    String description();

    Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException;
}
