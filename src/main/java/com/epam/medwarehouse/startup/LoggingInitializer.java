package com.epam.medwarehouse.startup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Sends log records to a file instead of the console, so the user sees friendly messages while the
 * developer gets the stack traces.
 */
public final class LoggingInitializer {

    private LoggingInitializer() {
    }

    /**
     * Configures the root logger to append to the file. Logging is optional: if the file cannot be
     * opened, the application keeps working without it.
     *
     * @return {@code true} if file logging was enabled
     */
    public static boolean init(Path logFile) {
        Logger root = Logger.getLogger("");
        for (Handler handler : root.getHandlers()) {
            root.removeHandler(handler);
            handler.close();
        }
        try {
            Path directory = logFile.toAbsolutePath().getParent();
            if (directory != null) {
                Files.createDirectories(directory);
            }
            FileHandler file = new FileHandler(logFile.toString(), true);
            file.setFormatter(new SimpleFormatter());
            file.setEncoding("UTF-8");
            root.addHandler(file);
            root.setLevel(Level.INFO);
            return true;
        } catch (IOException | SecurityException e) {
            return false;
        }
    }
}
