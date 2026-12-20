package com.epam.medwarehouse.view;

import java.io.Serial;

/** Unrecoverable problem of the view, such as an unreadable input. */
public class ViewException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ViewException(String message, Throwable cause) {
        super(message, cause);
    }
}
