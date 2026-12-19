package com.epam.medwarehouse.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Overview of the whole inventory on a date.
 *
 * @param date       date the figures were calculated for
 * @param categories figures per category
 */
public record InventorySummary(LocalDate date, List<CategorySummary> categories) {

    public InventorySummary {
        Objects.requireNonNull(date, "date");
        categories = List.copyOf(categories);
    }

    public int totalItems() {
        return categories.stream().mapToInt(CategorySummary::items).sum();
    }

    public long totalUnits() {
        return categories.stream().mapToLong(CategorySummary::units).sum();
    }

    public BigDecimal totalValue() {
        return categories.stream().map(CategorySummary::value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int totalExpired() {
        return categories.stream().mapToInt(CategorySummary::expired).sum();
    }

    public int totalOutOfStock() {
        return categories.stream().mapToInt(CategorySummary::outOfStock).sum();
    }
}
