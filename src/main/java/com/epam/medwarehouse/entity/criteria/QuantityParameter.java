package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

import java.util.Objects;

/** Matches medications whose quantity in stock lies within the range. */
public record QuantityParameter(Range<Integer> range) implements Parameter<Medication<?>> {

    public QuantityParameter {
        Objects.requireNonNull(range, "range").requireFromAtLeast(0, "Quantity");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && range.isIn(medication.getQuantity());
    }
}
