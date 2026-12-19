package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

import java.time.LocalDate;
import java.util.Objects;

/** Matches medications whose expiry date lies within the range. */
public record ExpiryDateParameter(Range<LocalDate> range) implements Parameter<Medication<?>> {

    public ExpiryDateParameter {
        Objects.requireNonNull(range, "range");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && medication.getExpiryDate() != null && range.isIn(medication.getExpiryDate());
    }
}
