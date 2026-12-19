package com.epam.medwarehouse.dao;

import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DaoProviderTest {

    private final MedicationDao<Tablet> tablets = new SourceBackedDao<>(new StubSource<>(Tablet.class, List.of()));
    private final MedicationDao<Syrup> syrups = new SourceBackedDao<>(new StubSource<>(Syrup.class, List.of()));

    @Test
    void returnsTheDaoRegisteredForTheType() throws DaoException {
        DaoProvider provider = DaoProvider.of(List.of(tablets, syrups));
        assertSame(tablets, provider.get(Tablet.class));
        assertSame(syrups, provider.get(Syrup.class));
        assertEquals(Set.of(Tablet.class, Syrup.class), provider.types());
    }

    @Test
    void missingTypeIsReportedAsDaoException() {
        DaoProvider provider = DaoProvider.of(List.of(tablets));
        DaoException e = assertThrows(DaoException.class, () -> provider.get(Ointment.class));
        assertTrue(e.getMessage().contains("Ointment"));
    }

    @Test
    void duplicateTypesAreRejected() {
        MedicationDao<Tablet> another = new SourceBackedDao<>(new StubSource<>(Tablet.class, List.of()));
        assertThrows(IllegalArgumentException.class, () -> DaoProvider.of(List.of(tablets, another)));
    }

    @Test
    void typesViewIsUnmodifiable() {
        DaoProvider provider = DaoProvider.of(List.of(tablets));
        assertThrows(UnsupportedOperationException.class, () -> provider.types().clear());
    }
}
