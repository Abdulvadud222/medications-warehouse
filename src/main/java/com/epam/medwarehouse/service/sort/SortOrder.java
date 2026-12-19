package com.epam.medwarehouse.service.sort;

import com.epam.medwarehouse.entity.Medication;

import java.util.Comparator;
import java.util.Objects;

/**
 * Sort order of a list of medications. Ties are always broken by id, so the order is stable and
 * predictable.
 *
 * @param field     property to sort by
 * @param direction ascending or descending
 */
public record SortOrder(SortField field, SortDirection direction) {

    /** Default order of listings: grouped by category, then by id. */
    public static final SortOrder DEFAULT = new SortOrder(SortField.CATEGORY, SortDirection.ASC);

    public SortOrder {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(direction, "direction");
    }

    public static SortOrder ascending(SortField field) {
        return new SortOrder(field, SortDirection.ASC);
    }

    public static SortOrder descending(SortField field) {
        return new SortOrder(field, SortDirection.DESC);
    }

    public Comparator<Medication<?>> comparator() {
        Comparator<Medication<?>> comparator = field.comparator();
        if (direction == SortDirection.DESC) {
            comparator = comparator.reversed();
        }
        return comparator.thenComparing(SortField.ID.comparator());
    }

    @Override
    public String toString() {
        return field.key() + " " + direction.key();
    }
}
