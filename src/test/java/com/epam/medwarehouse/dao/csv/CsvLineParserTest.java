package com.epam.medwarehouse.dao.csv;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvLineParserTest {

    private final CsvLineParser parser = new CsvLineParser(';');

    @Test
    void splitsAndTrimsValues() {
        assertEquals(List.of("a", "b c", "d"), parser.split(" a ; b c ;d"));
    }

    @Test
    void keepsEmptyValues() {
        assertEquals(List.of("a", "", ""), parser.split("a;;"));
    }

    @Test
    void quotedValuesMayContainTheDelimiterAndQuotes() {
        assertEquals(List.of("x", "Vitamin C; \"Extra\"", "y"), parser.split("x;\"Vitamin C; \"\"Extra\"\"\";y"));
    }

    @Test
    void quotesInsideAnUnquotedValueAreKept() {
        assertEquals(List.of("Dr. Reddy's", "5\" tube"), parser.split("Dr. Reddy's;5\" tube"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a;\"unclosed", "a;\"closed\" tail;b"})
    void malformedQuotesAreRejected(String line) {
        assertThrows(IllegalArgumentException.class, () -> parser.split(line));
    }
}
