package com.epam.medwarehouse.entity.criteria;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RangeTest {

    @ParameterizedTest
    @CsvSource({"10, true", "15, true", "20, true", "9, false", "21, false"})
    void closedRangeIncludesBothBounds(int value, boolean expected) {
        assertEquals(expected, Range.between(10, 20).isIn(value));
    }

    @Test
    void openRangesHaveOneBound() {
        assertTrue(Range.atLeast(10).isIn(Integer.MAX_VALUE));
        assertFalse(Range.atLeast(10).isIn(9));
        assertTrue(Range.atMost(LocalDate.of(2027, 1, 1)).isIn(LocalDate.of(2000, 1, 1)));
        assertFalse(Range.atMost(LocalDate.of(2027, 1, 1)).isIn(LocalDate.of(2027, 1, 2)));
        assertTrue(new Range<Integer>(null, null).isIn(-100));
    }

    @Test
    void exactlyMatchesOnlyOneValue() {
        Range<Integer> range = Range.exactly(500);
        assertTrue(range.isIn(500));
        assertFalse(range.isIn(499));
    }

    @Test
    void reversedBoundsAreRejected() {
        InvalidSearchArgumentException e = assertThrows(InvalidSearchArgumentException.class, () -> Range.between(20, 10));
        assertTrue(e.getMessage().contains("20"));
    }

    @Test
    void nullsAreRejected() {
        assertThrows(NullPointerException.class, () -> Range.between(null, 1));
        assertThrows(NullPointerException.class, () -> Range.exactly(null));
        assertThrows(NullPointerException.class, () -> Range.atLeast(1).isIn(null));
    }

    @Test
    void toStringUsesTheCommandSyntax() {
        assertEquals("5;20", Range.between(5, 20).toString());
        assertEquals(";20", Range.atMost(20).toString());
        assertEquals("5;", Range.atLeast(5).toString());
    }
}
