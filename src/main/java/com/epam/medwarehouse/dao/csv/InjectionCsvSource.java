package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.entity.AdministrationRoute;
import com.epam.medwarehouse.entity.Injection;

import java.util.List;

/** Reads injections. Specific columns: {@code volume_ml;ampoules_per_pack;route}. */
public class InjectionCsvSource extends AbstractMedicationCsvSource<Injection> {

    public InjectionCsvSource(String location) {
        super(location);
    }

    @Override
    public Class<Injection> type() {
        return Injection.class;
    }

    @Override
    protected List<String> specificColumns() {
        return List.of("volume_ml", "ampoules_per_pack", "route");
    }

    @Override
    protected Injection newMedication() {
        return new Injection();
    }

    @Override
    protected void readSpecificFields(Injection injection, CsvRecord record) {
        injection.setVolumeMl(record.integer("volume_ml"))
                .setAmpoulesPerPack(record.integer("ampoules_per_pack"))
                .setRoute(record.value("route", AdministrationRoute::parse));
    }
}
