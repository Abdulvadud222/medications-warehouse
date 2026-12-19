package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.AdministrationRoute;
import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.StorageCondition;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParameterTest {

    private final Medication<?> paracetamol = Medications.paracetamol();

    @Test
    void textParametersIgnoreCase() {
        assertAll(
                () -> assertTrue(new IdParameter("tab-001").test(paracetamol)),
                () -> assertFalse(new IdParameter("TAB-0").test(paracetamol)),
                () -> assertTrue(new NameParameter("CETAM").test(paracetamol)),
                () -> assertTrue(new ActiveIngredientParameter("paracet").test(paracetamol)),
                () -> assertTrue(new ManufacturerParameter("nobel").test(paracetamol)),
                () -> assertTrue(new CountryParameter("UZBEKISTAN").test(paracetamol)),
                () -> assertFalse(new CountryParameter("Uzbek").test(paracetamol)));
    }

    @Test
    void textParametersAreTrimmed() {
        assertTrue(new NameParameter("  para  ").test(paracetamol));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void textParametersRejectBlankValues(String value) {
        assertAll(
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new IdParameter(value)),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new NameParameter(value)),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new ActiveIngredientParameter(value)),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new ManufacturerParameter(value)),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new CountryParameter(value)),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new FlavorParameter(value)));
    }

    @Test
    void numericRangeParameters() {
        assertAll(
                () -> assertTrue(new PriceParameter(Range.between(new BigDecimal("2.40"), new BigDecimal("3"))).test(paracetamol)),
                () -> assertFalse(new PriceParameter(Range.atMost(new BigDecimal("2.39"))).test(paracetamol)),
                () -> assertTrue(new QuantityParameter(Range.atLeast(120)).test(paracetamol)),
                () -> assertFalse(new QuantityParameter(Range.atLeast(121)).test(paracetamol)),
                () -> assertTrue(new ExpiryDateParameter(Range.atMost(LocalDate.of(2027, 5, 31))).test(paracetamol)),
                () -> assertFalse(new ExpiryDateParameter(Range.atLeast(LocalDate.of(2027, 6, 1))).test(paracetamol)));
    }

    @Test
    void negativeRangesAreRejected() {
        assertAll(
                () -> assertThrows(InvalidSearchArgumentException.class,
                        () -> new PriceParameter(Range.atLeast(new BigDecimal("-1")))),
                () -> assertThrows(InvalidSearchArgumentException.class,
                        () -> new PriceParameter(Range.atMost(new BigDecimal("-1")))),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new QuantityParameter(Range.exactly(-3))),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new DosageParameter(Range.atMost(0))),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new WeightParameter(Range.exactly(0))),
                () -> assertThrows(InvalidSearchArgumentException.class, () -> new VolumeParameter<Syrup>(Range.exactly(0))));
    }

    @Test
    void flagAndEnumParameters() {
        assertAll(
                () -> assertTrue(new PrescriptionParameter(false).test(paracetamol)),
                () -> assertFalse(new PrescriptionParameter(true).test(paracetamol)),
                () -> assertTrue(new StorageParameter(StorageCondition.ROOM).test(paracetamol)),
                () -> assertFalse(new StorageParameter(StorageCondition.FRIDGE).test(paracetamol)));
    }

    @Test
    void categorySpecificParameters() {
        assertAll(
                () -> assertTrue(new DosageParameter(Range.exactly(500)).test(Medications.paracetamol())),
                () -> assertTrue(new CoatedParameter(true).test(Medications.amoxicillin())),
                () -> assertTrue(new FlavorParameter("rasp").test(Medications.ambroxol())),
                () -> assertTrue(new RouteParameter(AdministrationRoute.SUBCUTANEOUS).test(Medications.insulin())),
                () -> assertFalse(new RouteParameter(AdministrationRoute.INTRAVENOUS).test(Medications.insulin())),
                () -> assertTrue(new WeightParameter(Range.between(10, 20)).test(Medications.hydrocortisone())));
    }

    @Test
    void volumeParameterWorksForEveryVolumeMeasuredCategory() {
        VolumeParameter<Syrup> forSyrups = new VolumeParameter<>(Range.between(50, 150));
        VolumeParameter<Injection> forInjections = new VolumeParameter<>(Range.between(1, 5));
        assertTrue(forSyrups.test(Medications.ambroxol()));
        assertTrue(forInjections.test(Medications.insulin()));
    }

    @Test
    void parametersNeverMatchNull() {
        assertFalse(new NameParameter("a").test(null));
        assertFalse(new PrescriptionParameter(true).test(null));
        assertFalse(new DosageParameter(Range.atLeast(1)).test(null));
    }

    @Test
    void anyAndNoneParameters() {
        assertTrue(Parameter.any().test(paracetamol));
        assertFalse(Parameter.none().test(paracetamol));
    }
}
