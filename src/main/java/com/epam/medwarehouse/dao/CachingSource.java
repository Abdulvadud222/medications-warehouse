package com.epam.medwarehouse.dao;

import java.util.List;
import java.util.Objects;

/**
 * Decorator that loads the records of another source once and then serves them from memory,
 * so repeated searches do not re-read and re-parse the file. A failed load is not cached: the
 * next call tries again.
 *
 * @param <T> type of the records
 */
public final class CachingSource<T> implements Source<T> {

    private final Source<T> delegate;
    private List<T> cache;

    public CachingSource(Source<T> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
    }

    @Override
    public Class<T> type() {
        return delegate.type();
    }

    @Override
    public synchronized List<T> load() throws DaoException {
        if (cache == null) {
            cache = List.copyOf(delegate.load());
        }
        return cache;
    }

    /** Forgets the cached records; the next {@link #load()} reads the delegate again. */
    public synchronized void invalidate() {
        cache = null;
    }

    @Override
    public String description() {
        return delegate.description() + " (cached)";
    }
}
