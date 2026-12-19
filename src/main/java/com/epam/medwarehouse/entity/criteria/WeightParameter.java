package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Ointment;

import java.util.Objects;

/** Matches ointments whose tube weight (g) lies within the range. */
public record WeightParameter(Range<Integer> range) implements Parameter<Ointment> {

    public WeightParameter {
        Objects.requireNonNull(range, "range").requireFromAtLeast(1, "Weight");
    }

    @Override
    public boolean test(Ointment ointment) {
        return ointment != null && range.isIn(ointment.getWeightG());
    }
}
