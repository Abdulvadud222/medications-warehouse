package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.entity.criteria.Range;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueParserTest {

    @Test
    void parsesScalars() {
        assertEquals("abc", ValueParser.text().parse("  abc "));
        assertEquals(-12, ValueParser.integer().parse(" -12"));
        assertEquals(new BigDecimal("2.50"), ValueParser.decimal().parse("2.50"));
        assertEquals(LocalDate.of(2027, 6, 30), ValueParser.date().parse("2027-06-30"));
    }

    @ParameterizedTest
    @CsvSource({"yes, true", "Y, true", "TRUE, true", "no, false", "n, false", "False, false"})
    void parsesBooleans(String raw, boolean expected) {
        assertEquals(expected, ValueParser.bool().parse(raw));
    }

    @Test
    void parsesRanges() {
        ValueParser<Range<Integer>> range = ValueParser.range(ValueParser.integer());
        assertEquals(Range.between(5, 10), range.parse("5;10"));
        assertEquals(Range.atLeast(5), range.parse("5;"));
        assertEquals(Range.atMost(10), range.parse(" ; 10"));
        assertEquals(Range.exactly(7), range.parse("7"));
    }

    @ParameterizedTest
    @ValueSource(strings = {";", "1;2;3", "a;5", "10;5", "x"})
    void invalidRangesAreRejected(String raw) {
        assertThrows(IllegalArgumentException.class, () -> ValueParser.range(ValueParser.integer()).parse(raw));
    }

    @Test
    void invalidScalarsGiveReadableMessages() {
        assertTrue(assertThrows(IllegalArgumentException.class, () -> ValueParser.integer().parse("1.5"))
                .getMessage().contains("whole number"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> ValueParser.decimal().parse("1,5"))
                .getMessage().contains("not a number"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> ValueParser.date().parse("2027-02-30"))
                .getMessage().contains("yyyy-MM-dd"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> ValueParser.bool().parse("maybe"))
                .getMessage().contains("yes or no"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.text().parse(" "));
    }

    @Test
    void boundedIntegers() {
        ValueParser<Integer> parser = ValueParser.integerBetween(0, 10);
        assertEquals(10, parser.parse("10"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("11"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("-1"));
    }

    @Test
    void mapComposesParsers() {
        assertEquals(4, ValueParser.text().map(String::length).parse("abcd"));
    }
}
