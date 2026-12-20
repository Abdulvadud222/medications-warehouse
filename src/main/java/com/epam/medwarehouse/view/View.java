package com.epam.medwarehouse.view;

/** Presentation layer: talks to the user and passes requests to the controller. */
public interface View {

    /** Message shown by {@link #crash()}. */
    String CRASH_MESSAGE = "Sorry, something went wrong and the application has to stop."
            + System.lineSeparator() + "The details were written to the log file.";

    /** Runs the interaction loop until the user exits or the input ends. */
    void start();

    /** Tells the user, in plain words, that the application failed and has to stop. */
    void crash();
}
