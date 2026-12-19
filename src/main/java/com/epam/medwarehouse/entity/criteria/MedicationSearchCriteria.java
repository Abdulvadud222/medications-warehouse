package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Default {@link SearchCriteria}: all parameters must match (logical AND). */
final class MedicationSearchCriteria<M extends Medication<?>> implements SearchCriteria<M> {

    private final Class<M> type;
    private final List<Parameter<? super M>> parameters = new ArrayList<>();

    MedicationSearchCriteria(Class<M> type) {
        this.type = Objects.requireNonNull(type, "type");
    }

    @Override
    public Class<M> type() {
        return type;
    }

    @Override
    public SearchCriteria<M> add(Parameter<? super M> parameter) {
        parameters.add(Objects.requireNonNull(parameter, "parameter"));
        return this;
    }

    @Override
    public SearchCriteria<M> addFor(Class<?> target, Parameter<?> parameter) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(parameter, "parameter");
        if (!supports(target)) {
            throw new InvalidSearchArgumentException(
                    "parameter for " + target.getSimpleName() + " can't be applied to " + type.getSimpleName());
        }
        // Safe: target is a supertype of M, so a parameter written for target accepts any M.
        @SuppressWarnings("unchecked")
        Parameter<? super M> typed = (Parameter<? super M>) parameter;
        return add(typed);
    }

    @Override
    public boolean test(Medication<?> medication) {
        if (!type.isInstance(medication)) {
            return false;
        }
        M typed = type.cast(medication);
        return parameters.stream().allMatch(parameter -> parameter.test(typed));
    }

    @Override
    public List<Parameter<? super M>> parameters() {
        return List.copyOf(parameters);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MedicationSearchCriteria<?> that)) {
            return false;
        }
        return type.equals(that.type) && parameters.equals(that.parameters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, parameters);
    }

    @Override
    public String toString() {
        return "SearchCriteria{type=" + type.getSimpleName() + ", parameters=" + parameters + "}";
    }
}
