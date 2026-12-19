package com.epam.medwarehouse.service.sort;

import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortOrderTest {

    private final List<Medication<?>> medications = List.of(Medications.hydrocortisone(), Medications.paracetamol(),
            Medications.insulin(), Medications.amoxicillin(), Medications.ambroxol());

    private List<String> sortedIds(SortOrder order) {
        List<Medication<?>> copy = new ArrayList<>(medications);
        copy.sort(order.comparator());
        return copy.stream().map(Medication::getId).toList();
    }

    @Test
    void sortsByEachField() {
        assertEquals(List.of("TAB-001", "TAB-002", "SYR-001", "INJ-001", "OIN-001"), sortedIds(SortOrder.DEFAULT));
        assertEquals(List.of("SYR-001", "TAB-002", "OIN-001", "INJ-001", "TAB-001"),
                sortedIds(SortOrder.ascending(SortField.NAME)));
        assertEquals(List.of("TAB-001", "SYR-001", "OIN-001", "TAB-002", "INJ-001"),
                sortedIds(SortOrder.ascending(SortField.PRICE)));
        assertEquals(List.of("TAB-001", "SYR-001", "OIN-001", "TAB-002", "INJ-001"),
                sortedIds(SortOrder.descending(SortField.QUANTITY)));
        assertEquals(List.of("SYR-001", "TAB-002", "INJ-001", "TAB-001", "OIN-001"),
                sortedIds(SortOrder.ascending(SortField.EXPIRY)));
        assertEquals(List.of("INJ-001", "TAB-001", "SYR-001", "TAB-002", "OIN-001"),
                sortedIds(SortOrder.descending(SortField.VALUE)));
        assertEquals(List.of("SYR-001", "OIN-001", "TAB-001", "TAB-002", "INJ-001"),
                sortedIds(SortOrder.ascending(SortField.MANUFACTURER)));
    }

    @Test
    void tiesAreBrokenById() {
        List<Medication<?>> sameName = new ArrayList<>(List.of(
                Medications.paracetamol().setId("B"), Medications.paracetamol().setId("A")));
        sameName.sort(SortOrder.descending(SortField.NAME).comparator());
        assertEquals("A", sameName.get(0).getId());
    }

    @ParameterizedTest
    @EnumSource(SortField.class)
    void everyFieldIsFoundByItsKey(SortField field) {
        assertEquals(Optional.of(field), SortField.fromKey(field.key().toUpperCase()));
        assertTrue(SortField.keys().contains(field.key()));
    }

    @Test
    void unknownKeysGiveEmptyResults() {
        assertTrue(SortField.fromKey("colour").isEmpty());
        assertTrue(SortField.fromKey(null).isEmpty());
        assertTrue(SortDirection.fromKey("up").isEmpty());
        assertEquals(Optional.of(SortDirection.DESC), SortDirection.fromKey(" Desc "));
    }

    @Test
    void toStringIsReadable() {
        assertEquals("price desc", SortOrder.descending(SortField.PRICE).toString());
    }
}
