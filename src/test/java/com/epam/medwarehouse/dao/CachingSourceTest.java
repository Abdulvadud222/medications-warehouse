package com.epam.medwarehouse.dao;

import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CachingSourceTest {

    @Test
    void delegateIsLoadedOnlyOnce() throws DaoException {
        StubSource<Tablet> stub = new StubSource<>(Tablet.class, List.of(Medications.paracetamol()));
        CachingSource<Tablet> cached = new CachingSource<>(stub);
        cached.load();
        cached.load();
        assertEquals(1, stub.loads());
        assertEquals(Tablet.class, cached.type());
        assertTrue(cached.description().endsWith("(cached)"));
    }

    @Test
    void invalidateForcesReload() throws DaoException {
        StubSource<Tablet> stub = new StubSource<>(Tablet.class, List.of());
        CachingSource<Tablet> cached = new CachingSource<>(stub);
        cached.load();
        cached.invalidate();
        cached.load();
        assertEquals(2, stub.loads());
    }

    @Test
    void failuresAreNotCached() {
        StubSource<Tablet> stub = StubSource.failing(Tablet.class);
        CachingSource<Tablet> cached = new CachingSource<>(stub);
        assertThrows(DaoException.class, cached::load);
        assertThrows(DaoException.class, cached::load);
        assertEquals(2, stub.loads());
    }

    @Test
    void cachedListCannotBeModified() throws DaoException {
        List<Tablet> items = new ArrayList<>(List.of(Medications.paracetamol()));
        CachingSource<Tablet> cached = new CachingSource<>(new StubSource<>(Tablet.class, items));
        List<Tablet> loaded = cached.load();
        assertThrows(UnsupportedOperationException.class, loaded::clear);
        items.clear();
        assertEquals(1, cached.load().size(), "cache is a defensive copy");
    }
}
