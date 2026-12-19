package com.epam.medwarehouse.service;

import com.epam.medwarehouse.dao.DaoProvider;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.entity.criteria.NameParameter;
import com.epam.medwarehouse.entity.criteria.PrescriptionParameter;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;
import com.epam.medwarehouse.service.impl.MedicationServiceImpl;
import com.epam.medwarehouse.service.sort.SortField;
import com.epam.medwarehouse.service.sort.SortOrder;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationServiceImplTest {

    private final MedicationService service = ServiceFixtures.service();

    private static List<String> ids(List<? extends Medication<?>> medications) {
        return medications.stream().map(Medication::getId).toList();
    }

    @Test
    void findsWithinOneCategory() throws ServiceException {
        List<Tablet> found = service.find(SearchCriteria.of(Tablet.class).add(new PrescriptionParameter(true)));
        assertEquals(List.of(Medications.amoxicillin()), found);
    }

    @Test
    void mergesSeveralCategoriesAndSortsTheResult() throws ServiceException {
        List<Medication<?>> found = service.find(List.of(
                SearchCriteria.of(Tablet.class).add(new NameParameter("o")),
                SearchCriteria.of(Syrup.class).add(new NameParameter("o"))), SortOrder.descending(SortField.PRICE));
        assertEquals(List.of("TAB-002", "SYR-001", "TAB-001"), ids(found));
    }

    @Test
    void findAllUsesTheRequestedOrder() throws ServiceException {
        assertEquals(List.of("INJ-001", "OIN-001", "SYR-001", "TAB-001", "TAB-002"),
                ids(service.findAll(EnumSet.allOf(Category.class), SortOrder.ascending(SortField.ID))));
        assertEquals(List.of("TAB-001", "TAB-002", "SYR-001", "INJ-001", "OIN-001"),
                ids(service.findAll(EnumSet.allOf(Category.class), SortOrder.DEFAULT)));
        assertEquals(List.of("TAB-002", "TAB-001"),
                ids(service.findAll(EnumSet.of(Category.TABLETS), SortOrder.ascending(SortField.QUANTITY))));
    }

    @Test
    void resultIsUnmodifiable() throws ServiceException {
        List<Medication<?>> all = service.findAll(EnumSet.allOf(Category.class), SortOrder.DEFAULT);
        assertThrows(UnsupportedOperationException.class, all::clear);
    }

    @Test
    void findsByIdIgnoringCase() throws ServiceException {
        assertEquals(Medications.insulin(), service.findById("inj-001").orElseThrow());
        assertTrue(service.findById("NOPE-1").isEmpty());
    }

    @Test
    void findsExpiredMedications() throws ServiceException {
        assertEquals(List.of("SYR-001"), ids(service.findExpired()));
    }

    @Test
    void findsMedicationsExpiringSoonButNotTheExpiredOnes() throws ServiceException {
        assertEquals(List.of(), ids(service.findExpiringWithin(0)));
        assertEquals(List.of("TAB-002"), ids(service.findExpiringWithin(21)));
        assertEquals(List.of("TAB-002", "INJ-001"), ids(service.findExpiringWithin(71)));
    }

    @Test
    void findsLowStockScarcestFirst() throws ServiceException {
        assertEquals(List.of("INJ-001", "TAB-002"), ids(service.findLowStock(15)));
        assertEquals(List.of(), ids(service.findLowStock(0)));
    }

    @Test
    void negativeArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.findExpiringWithin(-1));
        assertThrows(IllegalArgumentException.class, () -> service.findLowStock(-1));
    }

    @Test
    void summarizesTheInventory() throws ServiceException {
        InventorySummary summary = service.summarize();
        CategorySummary tablets = summary.categories().get(0);
        assertAll(
                () -> assertEquals(ServiceFixtures.TODAY, summary.date()),
                () -> assertEquals(Category.TABLETS, tablets.category()),
                () -> assertEquals(2, tablets.items()),
                () -> assertEquals(135, tablets.units()),
                () -> assertEquals(new BigDecimal("391.50"), tablets.value()),
                () -> assertEquals(5, summary.totalItems()),
                () -> assertEquals(208, summary.totalUnits()),
                () -> assertEquals(new BigDecimal("1028.00"), summary.totalValue()),
                () -> assertEquals(1, summary.totalExpired()),
                () -> assertEquals(0, summary.totalOutOfStock()));
    }

    @Test
    void daoFailureBecomesServiceException() {
        MedicationService broken = ServiceFixtures.serviceWithBrokenSyrups();
        ServiceException e = assertThrows(ServiceException.class,
                () -> broken.findAll(EnumSet.allOf(Category.class), SortOrder.DEFAULT));
        assertTrue(e.getMessage().contains("syrup"), e.getMessage());
        assertInstanceOf(com.epam.medwarehouse.dao.DaoException.class, e.getCause());
        assertThrows(ServiceException.class, broken::summarize);
        assertThrows(ServiceException.class, broken::findExpired);
    }

    @Test
    void missingDaoBecomesServiceException() {
        MedicationService empty = new MedicationServiceImpl(DaoProvider.of(List.of()), ServiceFixtures.clock());
        assertThrows(ServiceException.class, () -> empty.find(SearchCriteria.of(Tablet.class)));
    }

    @Test
    void todayComesFromTheClock() {
        assertEquals(ServiceFixtures.TODAY, service.today());
    }
}
