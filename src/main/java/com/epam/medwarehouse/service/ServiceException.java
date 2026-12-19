package com.epam.medwarehouse.service;

import java.io.Serial;

/** Checked exception signalling that a business operation could not be completed. */
public class ServiceException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
