package com.epam.medwarehouse.controller;

/**
 * Entry point of the controller layer: executes a request and returns a response. The controller
 * neither reads input nor prints output; that is the job of the view.
 */
public interface Controller {

    /** Executes the request. Never throws: every problem is reported as an error response. */
    Response execute(Request request);
}
