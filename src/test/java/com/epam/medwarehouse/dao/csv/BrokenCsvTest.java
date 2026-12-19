package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.dao.DaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrokenCsvTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "bad-number.csv        | line 2: column 'price': 'abc' is not a decimal number",
            "bad-date.csv          | line 2: column 'expiry_date': '31.05.2027' is not a date",
            "bad-storage.csv       | line 2: column 'storage': unknown storage condition 'warm'",
            "negative-price.csv    | line 2: price must not be negative",
            "wrong-field-count.csv | line 2: expected 13 values but found 12",
            "unclosed-quote.csv    | line 2: quoted value is not closed",
            "duplicate-id.csv      | line 3: duplicate id 'tab-001'",
            "missing-column.csv    | line 1: header lacks required column(s) [tablets_per_pack]",
            "empty.csv             | is empty: the header line is missing",
            "empty-name.csv        | line 2: column 'name' must not be empty"
    })
    void invalidFilesAreReportedWithFileAndLine(String file, String expectedMessage) {
        DaoException e = assertThrows(DaoException.class,
                () -> new TabletCsvSource("test-data/broken/" + file).load());
        assertTrue(e.getMessage().contains(file), e.getMessage());
        assertTrue(e.getMessage().contains(expectedMessage), e.getMessage());
    }

    @Test
    void missingFileIsReported() {
        DaoException e = assertThrows(DaoException.class, () -> new TabletCsvSource("no/such/file.csv").load());
        assertTrue(e.getMessage().contains("was not found"));
    }

    @Test
    void blankLocationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TabletCsvSource(" "));
        assertThrows(NullPointerException.class, () -> new TabletCsvSource(null));
    }
}
