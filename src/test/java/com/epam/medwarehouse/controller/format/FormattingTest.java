package com.epam.medwarehouse.controller.format;

import com.epam.medwarehouse.service.ServiceException;
import com.epam.medwarehouse.service.ServiceFixtures;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormattingTest {

    private static final String NL = System.lineSeparator();
    private final MedicationFormatter formatter = new MedicationFormatter();

    @Test
    void tableAlignsColumns() {
        String table = new TextTable("A", "Number").alignRight(1).addRow("long text", "7").addRow("x", "123").render();
        assertEquals(String.join(NL,
                "A         | Number",
                "----------+-------",
                "long text |      7",
                "x         |    123"), table);
    }

    @Test
    void longCellsAreShortened() {
        String table = new TextTable("A").maxCellWidth(8).addRow("abcdefghijk").render();
        assertTrue(table.contains("abcde..."));
    }

    @Test
    void footerRowsAreSeparated() {
        String table = new TextTable("A").addRow("1").addFooterRow("total").render();
        assertEquals(String.join(NL, "A", "-----", "1", "-----", "total"), table);
    }

    @Test
    void rowsMustHaveOneCellPerColumn() {
        assertThrows(IllegalArgumentException.class, () -> new TextTable("A", "B").addRow("only one"));
        assertThrows(IllegalArgumentException.class, () -> new TextTable("A").maxCellWidth(2));
    }

    @Test
    void emptyResultSaysNothingWasFound() {
        assertEquals(MedicationFormatter.NOTHING_FOUND, formatter.table(List.of()));
    }

    @Test
    void medicationTableShowsDetailsAndFooter() {
        String table = formatter.table(List.of(Medications.paracetamol(), Medications.insulin()));
        assertAll(
                () -> assertTrue(table.contains("TAB-001 | Tablet")),
                () -> assertTrue(table.contains("500 mg, 20 tabs")),
                () -> assertTrue(table.contains("3 ml x 5 amp, SC")),
                () -> assertTrue(table.endsWith("2 medications found, 128 packages in stock, stock value 672.00.")));
    }

    @Test
    void extraColumnIsAppended() {
        String table = formatter.table(List.of(Medications.paracetamol()),
                new MedicationFormatter.Column("Note", m -> "hello"));
        assertTrue(table.lines().findFirst().orElseThrow().endsWith("| Note"));
        assertTrue(table.contains("| hello"));
    }

    @Test
    void detailsShowEveryFieldAndTheExpiryStatus() {
        String details = formatter.details(Medications.ambroxol(), LocalDate.of(2026, 12, 20));
        assertAll(
                () -> assertTrue(details.startsWith("SYR-001  Ambroxol Syrup  [Syrup]")),
                () -> assertTrue(details.contains("Manufacturer      : Berlin-Chemie (Germany)")),
                () -> assertTrue(details.contains("EXPIRED 19 days ago")),
                () -> assertTrue(details.contains("Per bottle        : 300 mg of active ingredient")),
                () -> assertTrue(details.contains("Flavor            : Raspberry")));
        assertTrue(formatter.details(Medications.insulin(), LocalDate.of(2026, 12, 20)).contains("SC (subcutaneous)"));
        assertTrue(formatter.details(Medications.hydrocortisone(), LocalDate.of(2026, 12, 20)).contains("15 g"));
        assertTrue(formatter.details(Medications.paracetamol().setQuantity(0), LocalDate.of(2026, 12, 20))
                .contains("0 packs (out of stock)"));
    }

    @Test
    void expiryStatusWording() {
        LocalDate expiry = Medications.paracetamol().getExpiryDate();
        assertEquals("expires today", MedicationFormatter.expiryStatus(Medications.paracetamol(), expiry));
        assertEquals("expires in 1 day", MedicationFormatter.expiryStatus(Medications.paracetamol(), expiry.minusDays(1)));
        assertEquals("EXPIRED 2 days ago", MedicationFormatter.expiryStatus(Medications.paracetamol(), expiry.plusDays(2)));
    }

    @Test
    void summaryHasATotalRow() throws ServiceException {
        String summary = formatter.summary(ServiceFixtures.service().summarize());
        assertTrue(summary.startsWith("Inventory on 2026-12-20"));
        assertTrue(summary.contains("total      |     5 |   208 |     1028.00 |       1 |            0"), summary);
    }
}
