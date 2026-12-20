package com.epam.medwarehouse;

import com.epam.medwarehouse.startup.Launcher;
import com.epam.medwarehouse.startup.LoggingInitializer;

import java.nio.file.Path;

/**
 * Entry point of the Medications Warehouse Search System.
 *
 * <pre>
 * java -jar medications-warehouse.jar                       interactive mode, default configuration
 * java -jar medications-warehouse.jar --batch commands.txt  run commands from a file
 * java -jar medications-warehouse.jar --help                options
 * </pre>
 */
public final class Main {

    private static final Path LOG_FILE = Path.of("logs", "medwarehouse.log");

    private Main() {
    }

    public static void main(String[] args) {
        if (!LoggingInitializer.init(LOG_FILE)) {
            System.err.println("Warning: the log file " + LOG_FILE + " cannot be written; continuing without logging.");
        }
        int exitCode = new Launcher(System.out).run(args);
        if (exitCode != Launcher.OK) {
            System.exit(exitCode);
        }
    }
}
