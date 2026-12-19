package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.StorageCondition;

import java.util.Objects;

/** Matches medications kept in the given storage condition. */
public record StorageParameter(StorageCondition condition) implements Parameter<Medication<?>> {

    public StorageParameter {
        Objects.requireNonNull(condition, "condition");
    }

    @Override
    public boolean test(Medication<?> medication) {
        return medication != null && medication.getStorageCondition() == condition;
    }
}
