package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Tablet;

import java.util.Objects;

/** Matches tablets whose dosage (mg) lies within the range. */
public record DosageParameter(Range<Integer> range) implements Parameter<Tablet> {

    public DosageParameter {
        Objects.requireNonNull(range, "range").requireFromAtLeast(1, "Dosage");
    }

    @Override
    public boolean test(Tablet tablet) {
        return tablet != null && range.isIn(tablet.getDosageMg());
    }
}
