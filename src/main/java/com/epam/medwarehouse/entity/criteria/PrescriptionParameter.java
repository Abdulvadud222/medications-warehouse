package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/** Matches prescription-only ({@code true}) or over-the-counter ({@code false}) medications. */
public record PrescriptionParameter(boolean required) implements Parameter<Medication<?>> {

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && medication.isPrescriptionRequired() == required;
    }
}
