package com.epam.medwarehouse.controller;

import java.util.Objects;

/** Default {@link Request} that wraps the command line. */
record SimpleRequest(String line) implements Request {

    SimpleRequest {
        Objects.requireNonNull(line, "line");
    }
}
