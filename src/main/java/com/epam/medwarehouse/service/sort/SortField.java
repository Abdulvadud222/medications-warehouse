package com.epam.medwarehouse.service.sort;

import com.epam.medwarehouse.entity.Medication;

import com.epam.medwarehouse.util.EnumLookup;

import java.util.Comparator;
import java.util.Optional;

/** Property a list of medications can be sorted by. */
public enum SortField {
    CATEGORY("category", Comparator.comparing((Medication<?> m) -> m.getCategory())),
    ID("id", Comparator.comparing((Medication<?> m) -> m.getId(), String.CASE_INSENSITIVE_ORDER)),
    NAME("name", Comparator.comparing((Medication<?> m) -> m.getName(), String.CASE_INSENSITIVE_ORDER)),
    MANUFACTURER("manufacturer",
            Comparator.comparing((Medication<?> m) -> m.getManufacturer().getName(), String.CASE_INSENSITIVE_ORDER)),
    PRICE("price", Comparator.comparing((Medication<?> m) -> m.getPrice())),
    QUANTITY("quantity", Comparator.comparingInt((Medication<?> m) -> m.getQuantity())),
    EXPIRY("expiry", Comparator.comparing((Medication<?> m) -> m.getExpiryDate())),
    VALUE("value", Comparator.comparing((Medication<?> m) -> m.getTotalCost()));

    private final String key;
    private final Comparator<Medication<?>> comparator;

    SortField(String key, Comparator<Medication<?>> comparator) {
        this.key = key;
        this.comparator = comparator;
    }

    public String key() {
        return key;
    }

    public Comparator<Medication<?>> comparator() {
        return comparator;
    }

    public static Optional<SortField> fromKey(String key) {
        return EnumLookup.find(SortField.class, key, SortField::key);
    }

    /** Pipe separated keys for help messages, e.g. {@code category|id|name}. */
    public static String keys() {
        return keys("|");
    }

    /** Keys joined with the given delimiter. */
    public static String keys(String delimiter) {
        return EnumLookup.join(SortField.class, SortField::key, delimiter);
    }
}
