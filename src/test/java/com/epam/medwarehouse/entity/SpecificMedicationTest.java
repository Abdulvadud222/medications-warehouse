package com.epam.medwarehouse.entity;

import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpecificMedicationTest {

    @Test
    void tabletCalculatesPricePerTablet() {
        assertEquals(new BigDecimal("0.12"), Medications.paracetamol().getPricePerTablet());
        assertEquals(new BigDecimal("0.00"), new Tablet().setPrice(BigDecimal.TEN).getPricePerTablet());
    }

    @Test
    void syrupCalculatesActiveIngredientPerBottle() {
        assertEquals(0, new BigDecimal("300").compareTo(Medications.ambroxol().getActiveIngredientPerBottleMg()));
    }

    @Test
    void syrupValidatesItsFields() {
        Syrup syrup = new Syrup();
        assertThrows(IllegalArgumentException.class, () -> syrup.setVolumeMl(0));
        assertThrows(IllegalArgumentException.class, () -> syrup.setConcentrationMgPerMl(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> syrup.setFlavor(""));
    }

    @Test
    void injectionCalculatesPricePerAmpoule() {
        assertEquals(new BigDecimal("9.60"), Medications.insulin().getPricePerAmpoule());
    }

    @Test
    void injectionValidatesItsFields() {
        Injection injection = new Injection();
        assertThrows(IllegalArgumentException.class, () -> injection.setAmpoulesPerPack(0));
        assertThrows(NullPointerException.class, () -> injection.setRoute(null));
    }

    @Test
    void ointmentConcentrationMustBeAPercentage() {
        Ointment ointment = new Ointment();
        assertThrows(IllegalArgumentException.class, () -> ointment.setConcentrationPercent(new BigDecimal("100.5")));
        assertThrows(IllegalArgumentException.class, () -> ointment.setConcentrationPercent(new BigDecimal("-1")));
        assertEquals(new BigDecimal("100"), ointment.setConcentrationPercent(new BigDecimal("100")).getConcentrationPercent());
    }

    @Test
    void liquidMedicationsShareTheVolumeBehaviour() {
        VolumeMeasured syrup = Medications.ambroxol();
        VolumeMeasured injection = Medications.insulin();
        assertEquals(100, syrup.getVolumeMl());
        assertEquals(3, injection.getVolumeMl());
    }

    @Test
    void visitorDispatchesToTheConcreteType() {
        MedicationVisitor<String> visitor = new MedicationVisitor<>() {
            @Override
            public String visitTablet(Tablet tablet) {
                return "tablet";
            }

            @Override
            public String visitSyrup(Syrup syrup) {
                return "syrup";
            }

            @Override
            public String visitInjection(Injection injection) {
                return "injection";
            }

            @Override
            public String visitOintment(Ointment ointment) {
                return "ointment";
            }
        };
        assertEquals("tablet", Medications.paracetamol().accept(visitor));
        assertEquals("syrup", Medications.ambroxol().accept(visitor));
        assertEquals("injection", Medications.insulin().accept(visitor));
        assertEquals("ointment", Medications.hydrocortisone().accept(visitor));
    }
}
