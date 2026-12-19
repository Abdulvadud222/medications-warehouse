package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.dao.Source;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;

import java.util.Objects;

/** Creates the CSV source for a category. */
public final class CsvSources {

    private CsvSources() {
    }

    /**
     * Returns a source that reads medications of the category from the given file. The switch is
     * exhaustive, so adding a category without a source does not compile.
     */
    public static Source<? extends Medication<?>> forCategory(Category category, String location) {
        Objects.requireNonNull(category, "category");
        return switch (category) {
            case TABLETS -> new TabletCsvSource(location);
            case SYRUPS -> new SyrupCsvSource(location);
            case INJECTIONS -> new InjectionCsvSource(location);
            case OINTMENTS -> new OintmentCsvSource(location);
        };
    }
}
