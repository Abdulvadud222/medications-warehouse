package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Syrup;

/** Matches syrups whose flavor contains the fragment (case-insensitive). */
public record FlavorParameter(String fragment) implements Parameter<Syrup> {

    public FlavorParameter {
        fragment = Texts.requireText(fragment, "Flavor");
    }

    @Override
    public boolean test(Syrup syrup) {
        return syrup != null && Texts.containsIgnoreCase(syrup.getFlavor(), fragment);
    }
}
