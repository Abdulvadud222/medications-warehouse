package com.epam.medwarehouse.controller;

/** Result of a request: text to show and whether the application should stop. */
public interface Response {

    /** Outcome of the request. */
    enum Status {
        /** The command was executed; the text is its result. */
        OK,
        /** The command could not be executed; the text explains why. */
        ERROR,
        /** The application should stop; the text is a farewell. */
        EXIT
    }

    Status status();

    String text();

    default boolean isExit() {
        return status() == Status.EXIT;
    }

    default boolean isError() {
        return status() == Status.ERROR;
    }

    static Response ok(String text) {
        return new SimpleResponse(Status.OK, text);
    }

    static Response error(String text) {
        return new SimpleResponse(Status.ERROR, text);
    }

    static Response exit(String text) {
        return new SimpleResponse(Status.EXIT, text);
    }
}
