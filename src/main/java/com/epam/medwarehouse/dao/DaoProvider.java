package com.epam.medwarehouse.dao;

import com.epam.medwarehouse.entity.Medication;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Type-safe registry of DAOs, one per medication type. It is the single place the service layer
 * gets DAOs from, so the service never creates DAL implementations itself. Instances are
 * immutable and therefore safe to share between threads.
 */
public final class DaoProvider {

    private final Map<Class<?>, MedicationDao<?>> daos;

    private DaoProvider(Map<Class<?>, MedicationDao<?>> daos) {
        this.daos = Collections.unmodifiableMap(daos);
    }

    /**
     * Creates a provider from the given DAOs.
     *
     * @throws IllegalArgumentException if two DAOs serve the same medication type
     */
    public static DaoProvider of(Collection<? extends MedicationDao<?>> daos) {
        Objects.requireNonNull(daos, "daos");
        Map<Class<?>, MedicationDao<?>> byType = new LinkedHashMap<>();
        for (MedicationDao<?> dao : daos) {
            Objects.requireNonNull(dao, "dao");
            if (byType.putIfAbsent(dao.type(), dao) != null) {
                throw new IllegalArgumentException("More than one DAO registered for " + dao.type().getSimpleName());
            }
        }
        return new DaoProvider(byType);
    }

    /**
     * Returns the DAO for the medication type.
     *
     * @throws DaoException if no DAO is registered for the type
     */
    public <M extends Medication<?>> MedicationDao<M> get(Class<M> type) throws DaoException {
        Objects.requireNonNull(type, "type");
        MedicationDao<?> dao = daos.get(type);
        if (dao == null) {
            throw new DaoException("No data source is configured for " + type.getSimpleName());
        }
        // Safe: of() stores every DAO under its own type().
        @SuppressWarnings("unchecked")
        MedicationDao<M> typed = (MedicationDao<M>) dao;
        return typed;
    }

    /** Medication types that have a registered DAO. */
    public Set<Class<?>> types() {
        return daos.keySet();
    }
}
