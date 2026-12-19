package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/** Matches the medication with exactly this id (case-insensitive). */
public record IdParameter(String id) implements Parameter<Medication<?>> {

    public IdParameter {
        id = Texts.requireText(id, "Id");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && id.equalsIgnoreCase(medication.getId());
    }
}
