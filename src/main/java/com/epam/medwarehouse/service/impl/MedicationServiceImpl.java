package com.epam.medwarehouse.service.impl;

import com.epam.medwarehouse.dao.DaoException;
import com.epam.medwarehouse.dao.DaoProvider;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.criteria.ExpiryDateParameter;
import com.epam.medwarehouse.entity.criteria.IdParameter;
import com.epam.medwarehouse.entity.criteria.Parameter;
import com.epam.medwarehouse.entity.criteria.QuantityParameter;
import com.epam.medwarehouse.entity.criteria.Range;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;
import com.epam.medwarehouse.service.CategorySummary;
import com.epam.medwarehouse.service.InventorySummary;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceException;
import com.epam.medwarehouse.service.sort.SortField;
import com.epam.medwarehouse.service.sort.SortOrder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/** {@link MedicationService} that reads data through the DAOs of a {@link DaoProvider}. */
public class MedicationServiceImpl implements MedicationService {

    private final DaoProvider daoProvider;
    private final Clock clock;

    public MedicationServiceImpl(DaoProvider daoProvider) {
        this(daoProvider, Clock.systemDefaultZone());
    }

    public MedicationServiceImpl(DaoProvider daoProvider, Clock clock) {
        this.daoProvider = Objects.requireNonNull(daoProvider, "daoProvider");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public <M extends Medication<?>> List<M> find(SearchCriteria<M> criteria) throws ServiceException {
        Objects.requireNonNull(criteria, "criteria");
        try {
            return daoProvider.get(criteria.type()).find(criteria);
        } catch (DaoException e) {
            throw new ServiceException("Unable to search " + criteria.type().getSimpleName().toLowerCase(Locale.ROOT)
                    + " data. " + e.getMessage(), e);
        }
    }

    @Override
    public List<Medication<?>> find(Collection<? extends SearchCriteria<?>> criteria, SortOrder order)
            throws ServiceException {
        Objects.requireNonNull(criteria, "criteria");
        Objects.requireNonNull(order, "order");
        List<Medication<?>> found = new ArrayList<>();
        for (SearchCriteria<?> single : criteria) {
            found.addAll(find(single));
        }
        found.sort(order.comparator());
        return List.copyOf(found);
    }

    @Override
    public List<Medication<?>> findAll(Collection<Category> categories, SortOrder order) throws ServiceException {
        Objects.requireNonNull(categories, "categories");
        return find(categories.stream().map(SearchCriteria::forCategory).toList(), order);
    }

    @Override
    public Optional<Medication<?>> findById(String id) throws ServiceException {
        List<Medication<?>> found = findEverywhere(new IdParameter(id), SortOrder.DEFAULT);
        return found.stream().findFirst();
    }

    @Override
    public List<Medication<?>> findExpired() throws ServiceException {
        LocalDate yesterday = today().minusDays(1);
        return findEverywhere(new ExpiryDateParameter(Range.atMost(yesterday)), SortOrder.ascending(SortField.EXPIRY));
    }

    @Override
    public List<Medication<?>> findExpiringWithin(int days) throws ServiceException {
        if (days < 0) {
            throw new IllegalArgumentException("Number of days must not be negative, but was " + days);
        }
        LocalDate today = today();
        return findEverywhere(new ExpiryDateParameter(Range.between(today, today.plusDays(days))),
                SortOrder.ascending(SortField.EXPIRY));
    }

    @Override
    public List<Medication<?>> findLowStock(int threshold) throws ServiceException {
        if (threshold < 0) {
            throw new IllegalArgumentException("Stock threshold must not be negative, but was " + threshold);
        }
        return findEverywhere(new QuantityParameter(Range.atMost(threshold)), SortOrder.ascending(SortField.QUANTITY));
    }

    @Override
    public InventorySummary summarize() throws ServiceException {
        LocalDate today = today();
        List<CategorySummary> summaries = new ArrayList<>();
        for (Category category : Category.values()) {
            List<? extends Medication<?>> medications = find(SearchCriteria.forCategory(category));
            summaries.add(summarize(category, medications, today));
        }
        return new InventorySummary(today, summaries);
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(clock);
    }

    private static CategorySummary summarize(Category category, List<? extends Medication<?>> medications,
                                             LocalDate today) {
        long units = medications.stream().mapToLong(Medication::getQuantity).sum();
        BigDecimal value = medications.stream().map(Medication::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        int expired = (int) medications.stream().filter(m -> m.isExpiredOn(today)).count();
        int outOfStock = (int) medications.stream().filter(m -> m.getQuantity() == 0).count();
        return new CategorySummary(category, medications.size(), units, value, expired, outOfStock);
    }

    /** Applies one common parameter to every category. */
    private List<Medication<?>> findEverywhere(Parameter<Medication<?>> parameter, SortOrder order)
            throws ServiceException {
        List<SearchCriteria<?>> criteria = Arrays.stream(Category.values())
                .<SearchCriteria<?>>map(category -> SearchCriteria.forCategory(category).add(parameter))
                .toList();
        return find(criteria, order);
    }
}
