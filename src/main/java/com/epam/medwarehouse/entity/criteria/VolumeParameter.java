package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.VolumeMeasured;

import java.util.Objects;

/**
 * Matches liquid medications (any category implementing {@link VolumeMeasured}) whose volume (ml)
 * lies within the range. The intersection bound lets one parameter serve several unrelated categories.
 *
 * @param <M> a medication that is measured in millilitres
 */
public record VolumeParameter<M extends Medication<?> & VolumeMeasured>(Range<Integer> range)
        implements Parameter<M> {

    public VolumeParameter {
        Objects.requireNonNull(range, "range").requireFromAtLeast(1, "Volume");
    }

    @Override
    public boolean test(M medication) {
        return medication != null && range.isIn(medication.getVolumeMl());
    }
}
