package com.epam.medwarehouse.startup;

import java.io.Serial;

/** The configuration is missing or invalid; the message tells the user what to fix. */
public class ConfigurationException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
