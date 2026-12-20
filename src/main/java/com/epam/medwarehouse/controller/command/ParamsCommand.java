package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.controller.argument.SearchParameterSpec;
import com.epam.medwarehouse.controller.argument.SearchParameters;
import com.epam.medwarehouse.controller.argument.Target;
import com.epam.medwarehouse.controller.format.TextTable;
import com.epam.medwarehouse.controller.parse.ParsedCommand;

import java.util.List;
import java.util.Set;

/** {@code params [category]}: reference of the search parameters. */
final class ParamsCommand extends AbstractCommand {

    private final SearchParameters parameters;

    ParamsCommand(SearchParameters parameters) {
        super("params", "params [category]", "list the search parameters of the 'find' command");
        this.parameters = parameters;
    }

    @Override
    public Response execute(ParsedCommand command) throws InvalidCommandException {
        requireAtMostPositional(command, 1);
        requireOnlyArguments(command.arguments(), Set.of());
        Target target = target(command, false);
        List<SearchParameterSpec> specs = target.all() ? parameters.all() : parameters.applicableTo(target.single());
        TextTable table = new TextTable("Parameter", "Applies to", "Meaning", "Example").maxCellWidth(60);
        specs.forEach(spec -> table.addRow(spec.key(), spec.categoriesText(), spec.description(), spec.example()));
        String nl = System.lineSeparator();
        return Response.ok("Search parameters" + (target.all() ? "" : " for " + target.single().alias()) + ":" + nl
                + table.render() + nl + nl
                + "Ranges: min;max, min; (at least) or ;max (at most). A single value means exactly that value." + nl
                + "Text parameters match ignoring case. Put values with spaces in double quotes: name=\"vitamin c\".");
    }
}
