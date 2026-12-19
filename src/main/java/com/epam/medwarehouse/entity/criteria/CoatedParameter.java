package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Tablet;

/** Matches coated or uncoated tablets. */
public record CoatedParameter(boolean coated) implements Parameter<Tablet> {

    @Override
    public boolean test(Tablet tablet) {
        return tablet != null && tablet.isCoated() == coated;
    }
}
