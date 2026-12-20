package com.epam.medwarehouse.controller;

/** A command line sent to the controller, e.g. {@code find tablets price=1;5}. */
public interface Request {

    String line();

    /** Creates a request; the view uses this factory instead of an implementation class. */
    static Request of(String line) {
        return new SimpleRequest(line);
    }
}
