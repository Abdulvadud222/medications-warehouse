package com.epam.medwarehouse.view;

/** Presentation layer: talks to the user and passes requests to the controller. */
public interface View {

    /** Runs the interaction loop until the user exits or the input ends. */
    void start();

    /** Tells the user, in plain words, that the application failed and has to stop. */
    void crash();
}
