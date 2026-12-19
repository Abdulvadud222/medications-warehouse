package com.epam.medwarehouse.dao;

import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;

import java.util.List;
import java.util.Objects;

/**
 * {@link MedicationDao} that reads records from a {@link Source} and filters them by the criteria.
 *
 * @param <M> medication type
 */
public final class SourceBackedDao<M extends Medication<?>> implements MedicationDao<M> {

    private final Source<M> source;

    public SourceBackedDao(Source<M> source) {
        this.source = Objects.requireNonNull(source, "source");
    }

    @Override
    public Class<M> type() {
        return source.type();
    }

    @Override
    public List<M> find(SearchCriteria<M> criteria) throws DaoException {
        Objects.requireNonNull(criteria, "criteria");
        if (!criteria.type().equals(type())) {
            throw new IllegalArgumentException("Criteria for " + criteria.type().getSimpleName()
                    + " passed to the DAO of " + type().getSimpleName());
        }
        return source.load().stream()
                .filter(criteria::test)
                .toList();
    }

    @Override
    public String toString() {
        return "SourceBackedDao{" + source.description() + "}";
    }
}
