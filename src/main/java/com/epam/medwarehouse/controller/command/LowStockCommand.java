package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.argument.ValueParser;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;

import java.util.Set;

/** {@code lowstock [threshold=N]}: medications to reorder. */
final class LowStockCommand extends AbstractCommand {

    static final int DEFAULT_THRESHOLD = 10;
    static final int MAX_THRESHOLD = 1_000_000;

    private final MedicationService service;
    private final MedicationFormatter formatter;

    LowStockCommand(MedicationService service, MedicationFormatter formatter) {
        super("lowstock", "lowstock [threshold=" + DEFAULT_THRESHOLD + "]",
                "show medications with at most the given number of packages left");
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireAtMostPositional(command, 0);
        requireOnlyArguments(command.arguments(), Set.of("threshold"));
        int threshold = command.arguments()
                .get("threshold", ValueParser.integerBetween(0, MAX_THRESHOLD), DEFAULT_THRESHOLD);
        return Response.ok("Medications with " + threshold + " or fewer packages:" + System.lineSeparator()
                + formatter.table(service.findLowStock(threshold)));
    }
}
