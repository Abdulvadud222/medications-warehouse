package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.entity.Ointment;

import java.util.List;

/** Reads ointments. Specific columns: {@code weight_g;concentration_percent}. */
public class OintmentCsvSource extends AbstractMedicationCsvSource<Ointment> {

    public OintmentCsvSource(String location) {
        super(location);
    }

    @Override
    public Class<Ointment> type() {
        return Ointment.class;
    }

    @Override
    protected List<String> specificColumns() {
        return List.of("weight_g", "concentration_percent");
    }

    @Override
    protected Ointment newMedication() {
        return new Ointment();
    }

    @Override
    protected void readSpecificFields(Ointment ointment, CsvRecord record) {
        ointment.setWeightG(record.integer("weight_g"))
                .setConcentrationPercent(record.decimal("concentration_percent"));
    }
}
