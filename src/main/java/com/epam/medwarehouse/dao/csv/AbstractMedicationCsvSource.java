package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.entity.Manufacturer;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.StorageCondition;

import java.util.List;
import java.util.stream.Stream;

/**
 * Reads the columns shared by all medications; subclasses add the columns of their category.
 *
 * @param <M> medication type
 */
public abstract class AbstractMedicationCsvSource<M extends Medication<M>> extends AbstractCsvSource<M> {

    public static final List<String> COMMON_COLUMNS = List.of(
            "id", "name", "active_ingredient", "manufacturer", "country",
            "price", "quantity", "expiry_date", "prescription", "storage");

    protected AbstractMedicationCsvSource(String location) {
        super(location);
    }

    /** Columns specific to the category. */
    protected abstract List<String> specificColumns();

    /** Creates an empty medication of the category. */
    protected abstract M newMedication();

    /** Fills the category specific fields from the record. */
    protected abstract void readSpecificFields(M medication, CsvRecord record);

    @Override
    protected final List<String> requiredColumns() {
        return Stream.concat(COMMON_COLUMNS.stream(), specificColumns().stream()).toList();
    }

    @Override
    protected final M parse(CsvRecord record) {
        M medication = newMedication()
                .setId(record.text("id"))
                .setName(record.text("name"))
                .setActiveIngredient(record.text("active_ingredient"))
                .setManufacturer(new Manufacturer(record.text("manufacturer"), record.text("country")))
                .setPrice(record.decimal("price"))
                .setQuantity(record.integer("quantity"))
                .setExpiryDate(record.date("expiry_date"))
                .setPrescriptionRequired(record.flag("prescription"))
                .setStorageCondition(record.value("storage", StorageCondition::parse));
        readSpecificFields(medication, record);
        return medication;
    }

    @Override
    protected final String idOf(M medication) {
        return medication.getId();
    }
}
