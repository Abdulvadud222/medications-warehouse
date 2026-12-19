package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/** Matches medications made in the given country (case-insensitive). */
public record CountryParameter(String country) implements Parameter<Medication<?>> {

    public CountryParameter {
        country = Texts.requireText(country, "Country");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && medication.getManufacturer() != null
                && country.equalsIgnoreCase(medication.getManufacturer().getCountry());
    }
}
