package com.epam.medwarehouse.controller.format;

import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.service.CategorySummary;
import com.epam.medwarehouse.service.InventorySummary;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/** Converts medications and reports into text for the user. */
public final class MedicationFormatter {

    public static final String NOTHING_FOUND = "No medications found.";

    private static final String NL = System.lineSeparator();

    private final SpecificsDescriber specifics = new SpecificsDescriber();
    private final DetailLines detailLines = new DetailLines();

    /**
     * Additional table column computed from a medication.
     *
     * @param header column title
     * @param value  cell value
     */
    public record Column(String header, Function<Medication<?>, String> value) {

        public Column {
            Objects.requireNonNull(header, "header");
            Objects.requireNonNull(value, "value");
        }
    }

    /** Table of medications with a footer, or {@link #NOTHING_FOUND} for an empty list. */
    public String table(List<? extends Medication<?>> medications) {
        return table(medications, null);
    }

    /** Same as {@link #table(List)} with one extra column at the end (may be {@code null}). */
    public String table(List<? extends Medication<?>> medications, Column extra) {
        if (medications.isEmpty()) {
            return NOTHING_FOUND;
        }
        String[] headers = {"ID", "Category", "Name", "Active ingredient", "Manufacturer", "Price", "Qty",
                "Expiry", "Rx", "Storage", "Details"};
        TextTable table = new TextTable(extra == null ? headers : append(headers, extra.header())).alignRight(5, 6);
        for (Medication<?> m : medications) {
            String[] cells = {m.getId(), m.getCategory().displayName(), m.getName(), m.getActiveIngredient(),
                    m.getManufacturer().getName(), m.getPrice().toPlainString(), String.valueOf(m.getQuantity()),
                    m.getExpiryDate().toString(), yesNo(m.isPrescriptionRequired()), m.getStorageCondition().code(),
                    m.accept(specifics)};
            table.addRow(extra == null ? cells : append(cells, extra.value().apply(m)));
        }
        return table.render() + NL + NL + footer(medications);
    }

    /** Every field of one medication, including calculated values and the expiry status. */
    public String details(Medication<?> m, LocalDate today) {
        Map<String, String> lines = new LinkedHashMap<>();
        lines.put("Active ingredient", m.getActiveIngredient());
        lines.put("Manufacturer", m.getManufacturer().toString());
        lines.put("Price", m.getPrice().toPlainString() + " per pack");
        lines.put("Quantity", m.getQuantity() + (m.getQuantity() == 0 ? " packs (out of stock)" : " packs"));
        lines.put("Stock value", m.getTotalCost().toPlainString());
        lines.put("Expiry date", m.getExpiryDate() + " (" + expiryStatus(m, today) + ")");
        lines.put("Prescription", m.isPrescriptionRequired() ? "required (Rx)" : "not required (OTC)");
        lines.put("Storage", m.getStorageCondition().code() + " (" + m.getStorageCondition().temperatureRange() + ")");
        lines.putAll(m.accept(detailLines));

        int width = lines.keySet().stream().mapToInt(String::length).max().orElse(0);
        StringBuilder out = new StringBuilder()
                .append(m.getId()).append("  ").append(m.getName()).append("  [").append(m.getCategory().displayName())
                .append(']');
        lines.forEach((label, value) -> out.append(NL).append("  ")
                .append(String.format("%-" + width + "s", label)).append(" : ").append(value));
        return out.toString();
    }

    /** Stock figures per category with a totals row. */
    public String summary(InventorySummary summary) {
        TextTable table = new TextTable("Category", "Items", "Units", "Stock value", "Expired", "Out of stock")
                .alignRight(1, 2, 3, 4, 5);
        for (CategorySummary c : summary.categories()) {
            table.addRow(c.category().alias(), String.valueOf(c.items()), String.valueOf(c.units()),
                    money(c.value()), String.valueOf(c.expired()), String.valueOf(c.outOfStock()));
        }
        table.addFooterRow("total", String.valueOf(summary.totalItems()), String.valueOf(summary.totalUnits()),
                money(summary.totalValue()), String.valueOf(summary.totalExpired()),
                String.valueOf(summary.totalOutOfStock()));
        return "Inventory on " + summary.date() + NL + NL + table.render();
    }

    /** Extra column with the expiry status on the given date. */
    public static Column expiryColumn(LocalDate today) {
        return new Column("Status", m -> expiryStatus(m, today));
    }

    /** Human readable expiry status, e.g. {@code expires in 12 days} or {@code EXPIRED 3 days ago}. */
    public static String expiryStatus(Medication<?> m, LocalDate today) {
        long days = m.daysUntilExpiry(today);
        if (days < 0) {
            return "EXPIRED " + plural(-days, "day") + " ago";
        }
        if (days == 0) {
            return "expires today";
        }
        return "expires in " + plural(days, "day");
    }

    static String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    private static String footer(List<? extends Medication<?>> medications) {
        long units = medications.stream().mapToLong(Medication::getQuantity).sum();
        BigDecimal value = medications.stream().map(Medication::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        return plural(medications.size(), "medication") + " found, " + plural(units, "package")
                + " in stock, stock value " + money(value) + ".";
    }

    private static String money(BigDecimal value) {
        return value.setScale(Medication.MONEY_SCALE, RoundingMode.HALF_UP).toPlainString();
    }

    private static String plural(long count, String noun) {
        return count + " " + noun + (count == 1 ? "" : "s");
    }

    private static String[] append(String[] array, String value) {
        String[] result = Arrays.copyOf(array, array.length + 1);
        result[array.length] = value;
        return result;
    }
}
