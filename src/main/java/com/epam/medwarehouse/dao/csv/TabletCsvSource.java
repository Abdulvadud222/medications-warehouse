package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.entity.Tablet;

import java.util.List;

/** Reads tablets. Specific columns: {@code dosage_mg;tablets_per_pack;coated}. */
public class TabletCsvSource extends AbstractMedicationCsvSource<Tablet> {

    public TabletCsvSource(String location) {
        super(location);
    }

    @Override
    public Class<Tablet> type() {
        return Tablet.class;
    }

    @Override
    protected List<String> specificColumns() {
        return List.of("dosage_mg", "tablets_per_pack", "coated");
    }

    @Override
    protected Tablet newMedication() {
        return new Tablet();
    }

    @Override
    protected void readSpecificFields(Tablet tablet, CsvRecord record) {
        tablet.setDosageMg(record.integer("dosage_mg"))
                .setTabletsPerPack(record.integer("tablets_per_pack"))
                .setCoated(record.flag("coated"));
    }
}
