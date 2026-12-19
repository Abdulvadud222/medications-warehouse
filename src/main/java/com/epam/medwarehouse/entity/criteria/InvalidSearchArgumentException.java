package com.epam.medwarehouse.entity.criteria;

import java.io.Serial;

/** Thrown when a search parameter or range is created with an impossible value. */
public class InvalidSearchArgumentException extends IllegalArgumentException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidSearchArgumentException(String message) {
        super(message);
    }
}
