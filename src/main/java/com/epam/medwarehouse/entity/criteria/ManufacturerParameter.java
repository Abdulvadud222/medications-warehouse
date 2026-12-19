package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/** Matches medications whose manufacturer name contains the fragment (case-insensitive). */
public record ManufacturerParameter(String fragment) implements Parameter<Medication<?>> {

    public ManufacturerParameter {
        fragment = Texts.requireText(fragment, "Manufacturer");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && medication.getManufacturer() != null
                && Texts.containsIgnoreCase(medication.getManufacturer().getName(), fragment);
    }
}
