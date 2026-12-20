package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.argument.Target;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;
import com.epam.medwarehouse.service.sort.SortField;
import com.epam.medwarehouse.service.sort.SortOrder;

/** {@code list [category|all] [sort=field] [order=asc|desc]}: every medication in the chosen order. */
final class ListCommand extends AbstractCommand {

    private final MedicationService service;
    private final MedicationFormatter formatter;

    ListCommand(MedicationService service, MedicationFormatter formatter) {
        super("list", "list [category|all] [sort=" + SortField.keys() + "] [order=asc|desc]",
                "show all medications, sorted in the selected order");
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireAtMostPositional(command, 1);
        if (!SORT_KEYS.containsAll(command.arguments().keys())) {
            throw usageError("search parameters are not allowed here, use 'find' to search");
        }
        Target target = target(command, false);
        SortOrder order = sortOrder(command.arguments());
        return Response.ok(formatter.table(service.findAll(target.categories(), order)));
    }
}
