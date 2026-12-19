package com.epam.medwarehouse.dao;

import java.io.Serial;

/** Checked exception signalling that data could not be obtained from the data source. */
public class DaoException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
