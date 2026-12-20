package com.epam.medwarehouse.controller;

import java.util.Objects;

/** Default {@link Response}. */
record SimpleResponse(Status status, String text) implements Response {

    SimpleResponse {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(text, "text");
    }
}
