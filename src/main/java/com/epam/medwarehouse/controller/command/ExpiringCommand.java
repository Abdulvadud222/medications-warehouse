package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.argument.ValueParser;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;

import java.time.LocalDate;
import java.util.Set;

/** {@code expiring [days=N]}: medications to sell first. */
final class ExpiringCommand extends AbstractCommand {

    static final int DEFAULT_DAYS = 30;
    static final int MAX_DAYS = 3650;

    private final MedicationService service;
    private final MedicationFormatter formatter;

    ExpiringCommand(MedicationService service, MedicationFormatter formatter) {
        super("expiring", "expiring [days=" + DEFAULT_DAYS + "]",
                "show medications that expire within the given number of days");
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireAtMostPositional(command, 0);
        requireOnlyArguments(command.arguments(), Set.of("days"));
        int days = command.arguments().get("days", ValueParser.integerBetween(0, MAX_DAYS), DEFAULT_DAYS);
        LocalDate today = service.today();
        String table = formatter.table(service.findExpiringWithin(days),
                new MedicationFormatter.Column("Status", m -> MedicationFormatter.expiryStatus(m, today)));
        return Response.ok("Medications expiring between " + today + " and " + today.plusDays(days) + ":"
                + System.lineSeparator() + table);
    }
}
