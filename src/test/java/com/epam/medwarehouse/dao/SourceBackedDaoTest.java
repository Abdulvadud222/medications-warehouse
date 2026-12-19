package com.epam.medwarehouse.dao;

import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.entity.criteria.DosageParameter;
import com.epam.medwarehouse.entity.criteria.NameParameter;
import com.epam.medwarehouse.entity.criteria.Range;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SourceBackedDaoTest {

    private final MedicationDao<Tablet> dao = new SourceBackedDao<>(
            new StubSource<>(Tablet.class, List.of(Medications.paracetamol(), Medications.amoxicillin())));

    @Test
    void findReturnsOnlyMatchingRecords() throws DaoException {
        List<Tablet> found = dao.find(SearchCriteria.of(Tablet.class).add(new DosageParameter(Range.atMost(300))));
        assertEquals(List.of(Medications.amoxicillin()), found);
    }

    @Test
    void findAllReturnsEverything() throws DaoException {
        assertEquals(2, dao.findAll().size());
    }

    @Test
    void emptyResultIsNotAnError() throws DaoException {
        assertTrue(dao.find(SearchCriteria.of(Tablet.class).add(new NameParameter("nothing"))).isEmpty());
    }

    @Test
    void sourceFailureIsPropagated() {
        MedicationDao<Tablet> failing = new SourceBackedDao<>(StubSource.failing(Tablet.class));
        assertThrows(DaoException.class, failing::findAll);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void criteriaOfAnotherTypeIsRejected() {
        SearchCriteria wrong = SearchCriteria.of(Syrup.class);
        assertThrows(IllegalArgumentException.class, () -> dao.find(wrong));
    }

    @Test
    void nullCriteriaIsRejected() {
        assertThrows(NullPointerException.class, () -> dao.find(null));
    }
}
