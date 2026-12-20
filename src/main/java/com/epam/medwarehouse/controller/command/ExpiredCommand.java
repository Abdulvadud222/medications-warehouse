package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;

import java.time.LocalDate;
import java.util.Set;

/** {@code expired}: medications that must be removed from sale. */
final class ExpiredCommand extends AbstractCommand {

    private final MedicationService service;
    private final MedicationFormatter formatter;

    ExpiredCommand(MedicationService service, MedicationFormatter formatter) {
        super("expired", "expired", "show medications whose expiry date has passed");
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireAtMostPositional(command, 0);
        requireOnlyArguments(command.arguments(), Set.of());
        LocalDate today = service.today();
        String table = formatter.table(service.findExpired(),
                new MedicationFormatter.Column("Status", m -> MedicationFormatter.expiryStatus(m, today)));
        return Response.ok("Expired medications on " + today + ":" + System.lineSeparator() + table);
    }
}
