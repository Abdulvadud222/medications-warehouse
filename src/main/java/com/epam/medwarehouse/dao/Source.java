package com.epam.medwarehouse.dao;

import java.util.List;

/**
 * Origin of records of one type, for example a CSV file. Hides where and how the data is stored.
 *
 * @param <T> type of the records
 */
public interface Source<T> {

    /** Type of the records the source produces. */
    Class<T> type();

    /** Reads all records. */
    List<T> load() throws DaoException;

    /** Short human readable description, such as the file name; used in messages. */
    String description();
}
