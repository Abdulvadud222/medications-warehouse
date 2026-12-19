package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/**
 * A single search condition checked against a medication.
 *
 * @param <M> medication type the parameter can be checked against
 */
@FunctionalInterface
public interface Parameter<M extends Medication<?>> {

    /** Returns {@code true} when the medication satisfies the condition. */
    boolean test(M medication);

    /** Parameter satisfied by every medication. */
    static <M extends Medication<?>> Parameter<M> any() {
        return medication -> true;
    }

    /** Parameter satisfied by no medication. */
    static <M extends Medication<?>> Parameter<M> none() {
        return medication -> false;
    }
}
