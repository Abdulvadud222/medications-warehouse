package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

import java.math.BigDecimal;
import java.util.Objects;

/** Matches medications whose package price lies within the range. */
public record PriceParameter(Range<BigDecimal> range) implements Parameter<Medication<?>> {

    public PriceParameter {
        Objects.requireNonNull(range, "range").requireFromAtLeast(BigDecimal.ZERO, "Price");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && range.isIn(medication.getPrice());
    }
}
