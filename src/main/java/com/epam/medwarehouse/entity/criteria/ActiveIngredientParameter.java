package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;

/** Matches medications whose active ingredient contains the fragment (case-insensitive). */
public record ActiveIngredientParameter(String fragment) implements Parameter<Medication<?>> {

    public ActiveIngredientParameter {
        fragment = Texts.requireText(fragment, "Active ingredient");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && Texts.containsIgnoreCase(medication.getActiveIngredient(), fragment);
    }
}
