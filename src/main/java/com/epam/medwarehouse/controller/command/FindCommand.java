package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.argument.CriteriaFactory;
import com.epam.medwarehouse.controller.argument.Target;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.controller.parse.Arguments;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;
import com.epam.medwarehouse.service.sort.SortOrder;

import java.util.List;

/** {@code find <category|all> param=value ...}: medications matching every given parameter. */
final class FindCommand extends AbstractCommand {

    private final MedicationService service;
    private final CriteriaFactory criteriaFactory;
    private final MedicationFormatter formatter;

    FindCommand(MedicationService service, CriteriaFactory criteriaFactory, MedicationFormatter formatter) {
        super("find", "find <category|all> <param>=<value> ... [sort=<field>] [order=asc|desc]",
                "search by any combination of parameters (type 'params' to list them)");
        this.service = service;
        this.criteriaFactory = criteriaFactory;
        this.formatter = formatter;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException, ServiceException {
        requireAtMostPositional(command, 1);
        Target target = target(command, true);
        SortOrder order = sortOrder(command.arguments());
        Arguments search = command.arguments().without(SORT_KEYS);
        List<SearchCriteria<?>> criteria = criteriaFactory.create(target, search);
        return Response.ok(formatter.table(service.find(criteria, order)));
    }
}
