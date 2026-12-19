package com.epam.medwarehouse.dao;

import java.util.List;

/** In-memory {@link Source} for tests that counts how many times it was loaded. */
public final class StubSource<T> implements Source<T> {

    private final Class<T> type;
    private final List<T> items;
    private final boolean failing;
    private int loads;

    public StubSource(Class<T> type, List<T> items) {
        this(type, items, false);
    }

    private StubSource(Class<T> type, List<T> items, boolean failing) {
        this.type = type;
        this.items = items;
        this.failing = failing;
    }

    public static <T> StubSource<T> failing(Class<T> type) {
        return new StubSource<>(type, List.of(), true);
    }

    @Override
    public Class<T> type() {
        return type;
    }

    @Override
    public List<T> load() throws DaoException {
        loads++;
        if (failing) {
            throw new DaoException("stub failure");
        }
        return items;
    }

    @Override
    public String description() {
        return "stub";
    }

    public int loads() {
        return loads;
    }
}
