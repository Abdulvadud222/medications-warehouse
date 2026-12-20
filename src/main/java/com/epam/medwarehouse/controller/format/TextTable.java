package com.epam.medwarehouse.controller.format;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Renders rows as a plain-text table with aligned columns. Long cells are shortened with "...". */
public final class TextTable {

    private static final int DEFAULT_MAX_CELL_WIDTH = 30;
    private static final String ELLIPSIS = "...";
    private static final String COLUMN_SEPARATOR = " | ";

    private final List<String> headers;
    private final Set<Integer> rightAligned = new HashSet<>();
    private final List<List<String>> rows = new ArrayList<>();
    private final List<List<String>> footer = new ArrayList<>();
    private int maxCellWidth = DEFAULT_MAX_CELL_WIDTH;

    public TextTable(String... headers) {
        this.headers = List.of(headers);
    }

    /** Sets the width after which cells are shortened (default 30). */
    public TextTable maxCellWidth(int width) {
        if (width <= ELLIPSIS.length()) {
            throw new IllegalArgumentException("Cell width must be greater than " + ELLIPSIS.length());
        }
        this.maxCellWidth = width;
        return this;
    }

    /** Right-aligns the columns with the given indexes (used for numbers). */
    public TextTable alignRight(int... columns) {
        Arrays.stream(columns).forEach(rightAligned::add);
        return this;
    }

    public TextTable addRow(String... cells) {
        rows.add(checked(cells));
        return this;
    }

    /** Adds a row separated from the data rows by a line, e.g. totals. */
    public TextTable addFooterRow(String... cells) {
        footer.add(checked(cells));
        return this;
    }

    public String render() {
        int[] widths = new int[headers.size()];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = Math.min(maxCellWidth, headers.get(i).length());
        }
        for (List<String> row : allRows()) {
            for (int i = 0; i < widths.length; i++) {
                widths[i] = Math.min(maxCellWidth, Math.max(widths[i], row.get(i).length()));
            }
        }
        StringBuilder out = new StringBuilder();
        appendRow(out, headers, widths);
        appendLine(out, widths);
        rows.forEach(row -> appendRow(out, row, widths));
        if (!footer.isEmpty()) {
            appendLine(out, widths);
            footer.forEach(row -> appendRow(out, row, widths));
        }
        return out.toString().stripTrailing();
    }

    private List<List<String>> allRows() {
        List<List<String>> all = new ArrayList<>(rows);
        all.addAll(footer);
        return all;
    }

    private List<String> checked(String[] cells) {
        if (cells.length != headers.size()) {
            throw new IllegalArgumentException("Expected " + headers.size() + " cells but got " + cells.length);
        }
        return Arrays.stream(cells).map(cell -> Objects.requireNonNullElse(cell, "")).toList();
    }

    private void appendRow(StringBuilder out, List<String> cells, int[] widths) {
        List<String> formatted = new ArrayList<>();
        for (int i = 0; i < widths.length; i++) {
            String cell = shorten(cells.get(i), widths[i]);
            String pattern = "%" + (rightAligned.contains(i) ? "" : "-") + widths[i] + "s";
            formatted.add(String.format(pattern, cell));
        }
        out.append(String.join(COLUMN_SEPARATOR, formatted).stripTrailing()).append(System.lineSeparator());
    }

    private static void appendLine(StringBuilder out, int[] widths) {
        List<String> dashes = Arrays.stream(widths).mapToObj("-"::repeat).toList();
        out.append(String.join("-+-", dashes)).append(System.lineSeparator());
    }

    private static String shorten(String cell, int width) {
        return cell.length() <= width ? cell : cell.substring(0, width - ELLIPSIS.length()) + ELLIPSIS;
    }
}
