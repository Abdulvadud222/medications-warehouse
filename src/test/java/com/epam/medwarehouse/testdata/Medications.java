package com.epam.medwarehouse.testdata;

import com.epam.medwarehouse.entity.AdministrationRoute;
import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.Manufacturer;
import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.StorageCondition;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Ready-made entities for tests. Every call returns a new instance. */
public final class Medications {

    private Medications() {
    }

    public static Tablet paracetamol() {
        return new Tablet()
                .setId("TAB-001").setName("Paracetamol").setActiveIngredient("Paracetamol")
                .setManufacturer(new Manufacturer("Nobel Pharmsanoat", "Uzbekistan"))
                .setPrice(new BigDecimal("2.40")).setQuantity(120)
                .setExpiryDate(LocalDate.of(2027, 5, 31)).setPrescriptionRequired(false)
                .setStorageCondition(StorageCondition.ROOM)
                .setDosageMg(500).setTabletsPerPack(20).setCoated(false);
    }

    public static Tablet amoxicillin() {
        return new Tablet()
                .setId("TAB-002").setName("Amoxicillin").setActiveIngredient("Amoxicillin")
                .setManufacturer(new Manufacturer("Sandoz", "Austria"))
                .setPrice(new BigDecimal("6.90")).setQuantity(15)
                .setExpiryDate(LocalDate.of(2027, 1, 10)).setPrescriptionRequired(true)
                .setStorageCondition(StorageCondition.ROOM)
                .setDosageMg(250).setTabletsPerPack(16).setCoated(true);
    }

    public static Syrup ambroxol() {
        return new Syrup()
                .setId("SYR-001").setName("Ambroxol Syrup").setActiveIngredient("Ambroxol")
                .setManufacturer(new Manufacturer("Berlin-Chemie", "Germany"))
                .setPrice(new BigDecimal("3.75")).setQuantity(40)
                .setExpiryDate(LocalDate.of(2026, 12, 1)).setPrescriptionRequired(false)
                .setStorageCondition(StorageCondition.ROOM)
                .setVolumeMl(100).setConcentrationMgPerMl(new BigDecimal("3")).setFlavor("Raspberry");
    }

    public static Injection insulin() {
        return new Injection()
                .setId("INJ-001").setName("Insulin Glargine").setActiveIngredient("Insulin glargine")
                .setManufacturer(new Manufacturer("Sanofi", "France"))
                .setPrice(new BigDecimal("48.00")).setQuantity(8)
                .setExpiryDate(LocalDate.of(2027, 3, 1)).setPrescriptionRequired(true)
                .setStorageCondition(StorageCondition.FRIDGE)
                .setVolumeMl(3).setAmpoulesPerPack(5).setRoute(AdministrationRoute.SUBCUTANEOUS);
    }

    public static Ointment hydrocortisone() {
        return new Ointment()
                .setId("OIN-001").setName("Hydrocortisone Cream").setActiveIngredient("Hydrocortisone")
                .setManufacturer(new Manufacturer("Gedeon Richter", "Hungary"))
                .setPrice(new BigDecimal("4.10")).setQuantity(25)
                .setExpiryDate(LocalDate.of(2028, 2, 28)).setPrescriptionRequired(false)
                .setStorageCondition(StorageCondition.ROOM)
                .setWeightG(15).setConcentrationPercent(new BigDecimal("1"));
    }
}
