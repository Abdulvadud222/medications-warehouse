package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.dao.DaoException;
import com.epam.medwarehouse.entity.AdministrationRoute;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.Manufacturer;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.StorageCondition;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvSourceTest {

    @Test
    void readsTabletsSkippingCommentsAndBlankLines() throws DaoException {
        List<Tablet> tablets = new TabletCsvSource("test-data/tablets.csv").load();
        assertEquals(3, tablets.size());
        assertEquals(Medications.paracetamol(), tablets.get(0));
    }

    @Test
    void readsQuotedValuesAndCaseInsensitiveFlags() throws DaoException {
        Tablet vitamin = new TabletCsvSource("test-data/tablets.csv").load().get(2);
        assertAll(
                () -> assertEquals("Vitamin C; \"Extra\"", vitamin.getName()),
                () -> assertFalse(vitamin.isPrescriptionRequired()),
                () -> assertFalse(vitamin.isCoated()),
                () -> assertEquals(StorageCondition.ROOM, vitamin.getStorageCondition()));
    }

    @Test
    void readsSyrups() throws DaoException {
        List<Syrup> syrups = new SyrupCsvSource("test-data/syrups.csv").load();
        assertEquals(2, syrups.size());
        assertEquals(Medications.ambroxol(), syrups.get(0));
        assertEquals(StorageCondition.FRIDGE, syrups.get(1).getStorageCondition());
    }

    @Test
    void readsInjections() throws DaoException {
        List<Injection> injections = new InjectionCsvSource("test-data/injections.csv").load();
        assertEquals(Medications.insulin(), injections.get(0));
        assertEquals(AdministrationRoute.INTRAVENOUS, injections.get(1).getRoute());
    }

    @Test
    void readsOintments() throws DaoException {
        List<Ointment> ointments = new OintmentCsvSource("test-data/ointments.csv").load();
        assertEquals(Medications.hydrocortisone(), ointments.get(0));
        assertEquals(0, new BigDecimal("1.16").compareTo(ointments.get(1).getConcentrationPercent()));
    }

    @Test
    void columnsAreMatchedByNameAndExtraColumnsAreIgnored() throws DaoException {
        Tablet tablet = new TabletCsvSource("test-data/tablets-reordered.csv").load().get(0);
        Tablet expected = new Tablet().setId("TAB-777").setName("Reordered").setActiveIngredient("Ingredient")
                .setManufacturer(new Manufacturer("Maker", "Uzbekistan")).setPrice(BigDecimal.ONE).setQuantity(3)
                .setExpiryDate(LocalDate.of(2027, 1, 1)).setPrescriptionRequired(true)
                .setStorageCondition(StorageCondition.FRIDGE).setDosageMg(250).setTabletsPerPack(10).setCoated(true);
        assertEquals(expected, tablet);
    }

    @Test
    void byteOrderMarkIsIgnored() throws DaoException {
        assertEquals(1, new TabletCsvSource("test-data/tablets-bom.csv").load().size());
    }

    @Test
    void filesOnDiskAreReadBeforeTheClasspath(@TempDir Path dir) throws IOException, DaoException {
        Path file = dir.resolve("ointments.csv");
        Files.writeString(file, String.join(System.lineSeparator(),
                "id;name;active_ingredient;manufacturer;country;price;quantity;expiry_date;prescription;storage;weight_g;concentration_percent",
                "OIN-9;Disk Cream;Ingredient;Maker;Uzbekistan;1.00;1;2027-01-01;no;room;10;1"));
        List<Ointment> ointments = new OintmentCsvSource(file.toString()).load();
        assertEquals("Disk Cream", ointments.get(0).getName());
    }

    @Test
    void factoryCreatesASourceForEveryCategory() throws DaoException {
        for (Category category : Category.values()) {
            var source = CsvSources.forCategory(category, "test-data/" + category.alias() + ".csv");
            assertEquals(category.type(), source.type());
            List<? extends Medication<?>> loaded = source.load();
            assertFalse(loaded.isEmpty());
            assertTrue(loaded.stream().allMatch(m -> m.getCategory() == category));
        }
    }

    @Test
    void bundledInventoryIsValid() throws DaoException {
        int total = 0;
        for (Category category : Category.values()) {
            total += CsvSources.forCategory(category, "data/" + category.alias() + ".csv").load().size();
        }
        assertEquals(41, total);
    }
}
