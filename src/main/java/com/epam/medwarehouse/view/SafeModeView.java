package com.epam.medwarehouse.view;

import java.io.PrintStream;
import java.util.Objects;

/**
 * Minimal view used before the configuration is loaded: it cannot run commands, but it can always
 * report a crash to the user.
 */
public final class SafeModeView implements View {

    private final PrintStream out;

    public SafeModeView(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    public void start() {
        throw new IllegalStateException("The application is not configured");
    }

    @Override
    public void crash() {
        out.println(CRASH_MESSAGE);
    }
}
