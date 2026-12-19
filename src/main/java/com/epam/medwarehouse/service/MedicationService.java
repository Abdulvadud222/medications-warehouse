package com.epam.medwarehouse.service;

import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;
import com.epam.medwarehouse.service.sort.SortOrder;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Business operations of the medications warehouse. */
public interface MedicationService {

    /** Finds medications of one type that satisfy the criteria. */
    <M extends Medication<?>> List<M> find(SearchCriteria<M> criteria) throws ServiceException;

    /** Runs several criteria (usually one per category) and returns the merged result in the given order. */
    List<Medication<?>> find(Collection<? extends SearchCriteria<?>> criteria, SortOrder order) throws ServiceException;

    /** Returns every medication of the given categories in the given order. */
    List<Medication<?>> findAll(Collection<Category> categories, SortOrder order) throws ServiceException;

    /** Finds a medication by id (case-insensitive) in any category. */
    Optional<Medication<?>> findById(String id) throws ServiceException;

    /** Medications whose expiry date has already passed, the oldest first. */
    List<Medication<?>> findExpired() throws ServiceException;

    /**
     * Medications that are still usable but expire within the given number of days, the soonest first.
     *
     * @throws IllegalArgumentException if {@code days} is negative
     */
    List<Medication<?>> findExpiringWithin(int days) throws ServiceException;

    /**
     * Medications whose quantity is at or below the threshold, the scarcest first.
     *
     * @throws IllegalArgumentException if {@code threshold} is negative
     */
    List<Medication<?>> findLowStock(int threshold) throws ServiceException;

    /** Stock figures per category and in total. */
    InventorySummary summarize() throws ServiceException;

    /** Business date used for expiry calculations. */
    LocalDate today();
}
