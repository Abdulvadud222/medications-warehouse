package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/** Matches medications whose name contains the fragment (case-insensitive). */
public record NameParameter(String fragment) implements Parameter<Medication<?>> {

    public NameParameter {
        fragment = Texts.requireText(fragment, "Name");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && Texts.containsIgnoreCase(medication.getName(), fragment);
    }
}
