package com.epam.medwarehouse.service;

import com.epam.medwarehouse.dao.DaoProvider;
import com.epam.medwarehouse.dao.SourceBackedDao;
import com.epam.medwarehouse.dao.StubSource;
import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.service.impl.MedicationServiceImpl;
import com.epam.medwarehouse.testdata.Medications;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/** Service wired to in-memory data and a fixed clock. */
public final class ServiceFixtures {

    /** Business date of the fixtures. Ambroxol (2026-12-01) is expired on this date. */
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private ServiceFixtures() {
    }

    public static Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC);
    }

    public static MedicationService service() {
        return new MedicationServiceImpl(DaoProvider.of(List.of(
                new SourceBackedDao<>(new StubSource<>(Tablet.class,
                        List.of(Medications.paracetamol(), Medications.amoxicillin()))),
                new SourceBackedDao<>(new StubSource<>(Syrup.class, List.of(Medications.ambroxol()))),
                new SourceBackedDao<>(new StubSource<>(Injection.class, List.of(Medications.insulin()))),
                new SourceBackedDao<>(new StubSource<>(Ointment.class, List.of(Medications.hydrocortisone()))))),
                clock());
    }

    /** Service whose syrup data source always fails. */
    public static MedicationService serviceWithBrokenSyrups() {
        return new MedicationServiceImpl(DaoProvider.of(List.of(
                new SourceBackedDao<>(new StubSource<>(Tablet.class, List.of(Medications.paracetamol()))),
                new SourceBackedDao<>(StubSource.failing(Syrup.class)),
                new SourceBackedDao<>(new StubSource<>(Injection.class, List.of())),
                new SourceBackedDao<>(new StubSource<>(Ointment.class, List.of())))),
                clock());
    }
}
