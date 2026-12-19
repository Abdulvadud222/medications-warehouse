package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.entity.Syrup;

import java.util.List;

/** Reads syrups. Specific columns: {@code volume_ml;concentration_mg_per_ml;flavor}. */
public class SyrupCsvSource extends AbstractMedicationCsvSource<Syrup> {

    public SyrupCsvSource(String location) {
        super(location);
    }

    @Override
    public Class<Syrup> type() {
        return Syrup.class;
    }

    @Override
    protected List<String> specificColumns() {
        return List.of("volume_ml", "concentration_mg_per_ml", "flavor");
    }

    @Override
    protected Syrup newMedication() {
        return new Syrup();
    }

    @Override
    protected void readSpecificFields(Syrup syrup, CsvRecord record) {
        syrup.setVolumeMl(record.integer("volume_ml"))
                .setConcentrationMgPerMl(record.decimal("concentration_mg_per_ml"))
                .setFlavor(record.text("flavor"));
    }
}
