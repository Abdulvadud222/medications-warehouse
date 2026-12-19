package com.epam.medwarehouse.service;

import com.epam.medwarehouse.entity.Category;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Stock figures of one category.
 *
 * @param category   the category
 * @param items      number of different medications
 * @param units      packages in stock
 * @param value      value of the stock (price x quantity)
 * @param expired    medications whose expiry date has passed
 * @param outOfStock medications with zero quantity
 */
public record CategorySummary(Category category, int items, long units, BigDecimal value, int expired, int outOfStock) {

    public CategorySummary {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(value, "value");
    }
}
