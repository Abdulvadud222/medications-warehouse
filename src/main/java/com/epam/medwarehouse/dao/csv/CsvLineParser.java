package com.epam.medwarehouse.dao.csv;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits one CSV line into values. Values are separated by the delimiter and may be enclosed in
 * double quotes, so they can contain the delimiter; a doubled quote inside quotes stands for one quote.
 */
final class CsvLineParser {

    private static final char QUOTE = '"';

    private final char delimiter;

    CsvLineParser(char delimiter) {
        this.delimiter = delimiter;
    }

    /**
     * @throws IllegalArgumentException if a quoted value is not closed or is followed by other text
     */
    List<String> split(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        boolean afterClosingQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == QUOTE && i + 1 < line.length() && line.charAt(i + 1) == QUOTE) {
                    value.append(QUOTE);
                    i++;
                } else if (c == QUOTE) {
                    quoted = false;
                    afterClosingQuote = true;
                } else {
                    value.append(c);
                }
            } else if (c == delimiter) {
                values.add(value.toString().trim());
                value.setLength(0);
                afterClosingQuote = false;
            } else if (c == QUOTE && value.toString().isBlank() && !afterClosingQuote) {
                value.setLength(0);
                quoted = true;
            } else if (afterClosingQuote && !Character.isWhitespace(c)) {
                throw new IllegalArgumentException("unexpected text after a closing quote at position " + (i + 1));
            } else {
                value.append(c);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("quoted value is not closed");
        }
        values.add(value.toString().trim());
        return values;
    }
}
