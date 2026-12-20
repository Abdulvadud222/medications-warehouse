package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.controller.command.InvalidCommandException;
import com.epam.medwarehouse.controller.parse.Arguments;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.criteria.Parameter;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Turns the search arguments of a command into one {@link SearchCriteria} per category.
 *
 * <p>For a single category every argument must apply to it. For {@code all}, category specific
 * arguments narrow the search to the categories that support them: {@code find all volume=100}
 * searches syrups and injections only.</p>
 */
public final class CriteriaFactory {

    private final SearchParameters parameters;

    public CriteriaFactory(SearchParameters parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    public List<SearchCriteria<?>> create(Target target, Arguments arguments) throws InvalidCommandException {
        Map<SearchParameterSpec, Parameter<?>> parsed = parse(arguments);
        Set<Category> categories = EnumSet.copyOf(target.categories());
        for (SearchParameterSpec spec : parsed.keySet()) {
            if (!target.all() && !spec.appliesTo(target.single())) {
                throw new InvalidCommandException("Parameter '" + spec.key() + "' does not apply to "
                        + target.single().alias() + " (it applies to: " + spec.categoriesText()
                        + "). Type 'params " + target.single().alias() + "' to see the valid parameters.");
            }
            categories.retainAll(spec.categories());
        }
        if (categories.isEmpty()) {
            throw new InvalidCommandException("No category supports all of these parameters together: "
                    + parsed.keySet().stream().map(SearchParameterSpec::key).collect(Collectors.joining(", ")) + ".");
        }
        List<SearchCriteria<?>> criteria = new ArrayList<>();
        for (Category category : categories) {
            SearchCriteria<? extends Medication<?>> single = SearchCriteria.forCategory(category);
            parsed.forEach((spec, parameter) -> single.addFor(spec.target(), parameter));
            criteria.add(single);
        }
        return criteria;
    }

    private Map<SearchParameterSpec, Parameter<?>> parse(Arguments arguments) throws InvalidCommandException {
        Map<SearchParameterSpec, Parameter<?>> parsed = new LinkedHashMap<>();
        for (Map.Entry<String, String> argument : arguments.asMap().entrySet()) {
            SearchParameterSpec spec = parameters.find(argument.getKey()).orElseThrow(() -> new InvalidCommandException(
                    "Unknown search parameter '" + argument.getKey() + "'. Type 'params' to see the valid parameters."));
            parsed.put(spec, spec.parse(argument.getValue()));
        }
        return parsed;
    }
}
