package com.epam.medwarehouse.entity;

import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationTest {

    @Test
    void fluentSettersReturnTheConcreteType() {
        Tablet tablet = new Tablet();
        Tablet returned = tablet.setName("Aspirin").setDosageMg(100);
        assertSame(tablet, returned);
        assertEquals("Aspirin", tablet.getName());
        assertEquals(100, tablet.getDosageMg());
    }

    @Test
    void textIsTrimmed() {
        assertEquals("TAB-9", new Tablet().setId("  TAB-9 ").getId());
    }

    @Test
    void priceIsNormalizedToTwoDecimals() {
        assertEquals(new BigDecimal("2.50"), new Tablet().setPrice(new BigDecimal("2.5")).getPrice());
        assertEquals(new BigDecimal("2.47"), new Tablet().setPrice(new BigDecimal("2.4651")).getPrice());
    }

    @Test
    void totalCostIsPriceTimesQuantity() {
        Tablet tablet = Medications.paracetamol();
        assertEquals(new BigDecimal("288.00"), tablet.getTotalCost());
        assertEquals(new BigDecimal("0.00"), tablet.setQuantity(0).getTotalCost());
    }

    @Test
    void invalidValuesAreRejected() {
        Tablet tablet = new Tablet();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> tablet.setId(" ")),
                () -> assertThrows(IllegalArgumentException.class, () -> tablet.setName(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> tablet.setPrice(new BigDecimal("-0.01"))),
                () -> assertThrows(NullPointerException.class, () -> tablet.setPrice(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> tablet.setQuantity(-1)),
                () -> assertThrows(NullPointerException.class, () -> tablet.setExpiryDate(null)),
                () -> assertThrows(NullPointerException.class, () -> tablet.setManufacturer(null)),
                () -> assertThrows(NullPointerException.class, () -> tablet.setStorageCondition(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> tablet.setDosageMg(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> tablet.setTabletsPerPack(-5)));
    }

    @Test
    void expiryIsCalculatedRelativeToTheGivenDate() {
        Tablet tablet = Medications.paracetamol(); // expires 2027-05-31
        assertFalse(tablet.isExpiredOn(LocalDate.of(2027, 5, 31)), "usable on the expiry date itself");
        assertTrue(tablet.isExpiredOn(LocalDate.of(2027, 6, 1)));
        assertEquals(1, tablet.daysUntilExpiry(LocalDate.of(2027, 5, 30)));
        assertEquals(-1, tablet.daysUntilExpiry(LocalDate.of(2027, 6, 1)));
    }

    @Test
    void equalsAndHashCodeFollowTheContract() {
        Tablet first = Medications.paracetamol();
        Tablet second = Medications.paracetamol();
        Tablet third = Medications.paracetamol();
        assertAll(
                () -> assertEquals(first, first),
                () -> assertEquals(first, second),
                () -> assertEquals(second, first),
                () -> assertEquals(second, third),
                () -> assertEquals(first, third),
                () -> assertEquals(first.hashCode(), second.hashCode()),
                () -> assertNotEquals(null, first),
                () -> assertNotEquals(first, "TAB-001"));
    }

    @Test
    void specificFieldsTakePartInEquality() {
        assertNotEquals(Medications.paracetamol(), Medications.paracetamol().setCoated(true));
        assertNotEquals(Medications.paracetamol(), Medications.paracetamol().setDosageMg(1000));
        assertNotEquals(Medications.paracetamol(), Medications.paracetamol().setQuantity(1));
    }

    @Test
    void differentCategoriesAreNeverEqual() {
        Syrup syrup = new Syrup().setId("X");
        Tablet tablet = new Tablet().setId("X");
        assertNotEquals(syrup, tablet);
        assertNotEquals(tablet, syrup);
    }

    @Test
    void numericScaleDoesNotBreakEquality() {
        Syrup first = Medications.ambroxol().setConcentrationMgPerMl(new BigDecimal("3"));
        Syrup second = Medications.ambroxol().setConcentrationMgPerMl(new BigDecimal("3.00"));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void toStringContainsCalculatedValues() {
        String text = Medications.paracetamol().toString();
        assertAll(
                () -> assertTrue(text.startsWith("Tablet{id=TAB-001")),
                () -> assertTrue(text.contains("totalCost=288.00")),
                () -> assertTrue(text.contains("pricePerTablet=0.12")),
                () -> assertTrue(text.contains("dosageMg=500")));
    }

    @Test
    void entitiesAreSerializable() throws IOException, ClassNotFoundException {
        Medication<?>[] originals = {Medications.paracetamol(), Medications.ambroxol(),
                Medications.insulin(), Medications.hydrocortisone()};
        for (Medication<?> original : originals) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(original);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
                assertEquals(original, in.readObject());
            }
        }
    }

    @Test
    void publicNoArgConstructorsExist() throws ReflectiveOperationException {
        for (Category category : Category.values()) {
            Object instance = category.type().getConstructor().newInstance();
            assertEquals(category, ((Medication<?>) instance).getCategory());
        }
    }
}
