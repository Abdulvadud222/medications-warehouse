package com.epam.medwarehouse.controller.command;

import java.io.Serial;

/** Thrown when a request is malformed or its arguments are invalid. The message is shown to the user. */
public class InvalidCommandException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidCommandException(String message) {
        super(message);
    }
}
