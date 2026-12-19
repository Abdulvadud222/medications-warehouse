package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;

import java.util.List;

/**
 * Typed set of search parameters for one kind of medication. A medication matches the criteria
 * when it is of the criteria type and satisfies every parameter.
 *
 * @param <M> type of medications the criteria selects
 */
public interface SearchCriteria<M extends Medication<?>> {

    /** Type of medications the criteria selects. */
    Class<M> type();

    /** Adds a parameter that can be checked against {@code M} or any of its supertypes. */
    SearchCriteria<M> add(Parameter<? super M> parameter);

    /**
     * Adds a parameter whose medication type is only known at runtime, for example a parameter
     * chosen by the user. {@code target} is the type the parameter checks; it must be a supertype of
     * {@link #type()} (see {@link #supports(Class)}).
     *
     * @throws InvalidSearchArgumentException if the parameter does not apply to this criteria type
     */
    SearchCriteria<M> addFor(Class<?> target, Parameter<?> parameter);

    /** Checks whether parameters written for {@code target} can be applied to this criteria. */
    default boolean supports(Class<?> target) {
        return target.isAssignableFrom(type());
    }

    /** Returns {@code true} when the medication is of the criteria type and satisfies every parameter. */
    boolean test(Medication<?> medication);

    /** Parameters added so far, in the order they were added. */
    List<Parameter<? super M>> parameters();

    static <M extends Medication<?>> SearchCriteria<M> of(Class<M> type) {
        return new MedicationSearchCriteria<>(type);
    }

    /** Empty criteria that selects every medication of the category. */
    static SearchCriteria<? extends Medication<?>> forCategory(Category category) {
        return of(category.type());
    }
}
