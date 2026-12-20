package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;

import java.util.Set;

/** {@code show <id>}: every detail of one medication. */
final class ShowCommand extends AbstractCommand {

    private final MedicationService service;
    private final MedicationFormatter formatter;

    ShowCommand(MedicationService service, MedicationFormatter formatter) {
        super("show", "show <id>", "show every detail of one medication, e.g. show TAB-001");
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireOnlyArguments(command.arguments(), Set.of());
        if (command.positional().isEmpty()) {
            throw usageError("the medication id is missing");
        }
        requireAtMostPositional(command, 1);
        String id = command.positional().get(0);
        return service.findById(id)
                .map(medication -> Response.ok(formatter.details(medication, service.today())))
                .orElseGet(() -> Response.ok("No medication with id '" + id + "' was found."));
    }
}
