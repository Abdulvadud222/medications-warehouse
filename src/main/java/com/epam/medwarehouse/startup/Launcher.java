package com.epam.medwarehouse.startup;

import com.epam.medwarehouse.view.SafeModeView;
import com.epam.medwarehouse.view.View;

import java.io.PrintStream;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Runs the application and turns every failure into a message for the user and an exit code. */
public final class Launcher {

    public static final int OK = 0;
    public static final int FAILURE = 1;
    public static final int CONFIGURATION_ERROR = 2;
    public static final int USAGE_ERROR = 64;

    private static final Logger LOGGER = Logger.getLogger(Launcher.class.getName());

    private final PrintStream out;

    public Launcher(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out");
    }

    /** Parses the arguments, configures the layers and starts the view. Never throws. */
    public int run(String... args) {
        LaunchOptions options;
        try {
            options = LaunchOptions.parse(args);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            out.println(LaunchOptions.usage());
            return USAGE_ERROR;
        }
        if (options.help()) {
            out.println(LaunchOptions.usage());
            return OK;
        }
        View view = new SafeModeView(out);
        try {
            ApplicationContext context = new PropertiesConfig(options).init();
            view = context.get(View.class);
            view.start();
            return OK;
        } catch (ConfigurationException e) {
            LOGGER.log(Level.SEVERE, "Invalid configuration", e);
            out.println("Configuration error: " + e.getMessage());
            return CONFIGURATION_ERROR;
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "The application stopped because of an unexpected error", e);
            view.crash();
            return FAILURE;
        }
    }
}
