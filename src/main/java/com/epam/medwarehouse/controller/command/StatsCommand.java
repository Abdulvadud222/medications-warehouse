package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;

import java.util.Set;

/** {@code stats}: inventory overview. */
final class StatsCommand extends AbstractCommand {

    private final MedicationService service;
    private final MedicationFormatter formatter;

    StatsCommand(MedicationService service, MedicationFormatter formatter) {
        super("stats", "stats", "show stock figures per category");
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireAtMostPositional(command, 0);
        requireOnlyArguments(command.arguments(), Set.of());
        return Response.ok(formatter.summary(service.summarize()));
    }
}
