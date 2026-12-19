package com.epam.medwarehouse.dao;

import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;

import java.util.List;

/**
 * Public interface of the data access layer for one kind of medication.
 *
 * @param <M> medication type
 */
public interface MedicationDao<M extends Medication<?>> {

    /** Medication type served by this DAO. */
    Class<M> type();

    /** Finds medications that satisfy the criteria. */
    List<M> find(SearchCriteria<M> criteria) throws DaoException;

    /** Returns every stored medication of the DAO type. */
    default List<M> findAll() throws DaoException {
        return find(SearchCriteria.of(type()));
    }
}
