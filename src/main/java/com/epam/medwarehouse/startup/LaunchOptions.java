package com.epam.medwarehouse.startup;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Command-line options of the application.
 *
 * @param configName properties file to use (classpath name without extension, or a file path)
 * @param batchFile  file with commands to run in batch mode, if any
 * @param help       whether only the usage text should be printed
 */
public record LaunchOptions(String configName, Optional<Path> batchFile, boolean help) {

    public static final String DEFAULT_CONFIG = "app";

    public LaunchOptions {
        Objects.requireNonNull(configName, "configName");
        Objects.requireNonNull(batchFile, "batchFile");
    }

    /**
     * Parses {@code [config] [--config <name>] [--batch <file>] [--help]}.
     *
     * @throws IllegalArgumentException if the arguments are invalid
     */
    public static LaunchOptions parse(String... args) {
        String config = DEFAULT_CONFIG;
        Path batch = null;
        boolean help = false;
        boolean configGiven = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--help", "-h" -> help = true;
                case "--batch", "-b" -> {
                    if (batch != null) {
                        throw new IllegalArgumentException("Option " + arg + " is given more than once");
                    }
                    batch = Path.of(value(args, ++i, arg));
                }
                case "--config", "-c" -> {
                    if (configGiven) {
                        throw new IllegalArgumentException("The configuration is given more than once");
                    }
                    config = value(args, ++i, arg);
                    configGiven = true;
                }
                default -> {
                    if (arg.startsWith("-")) {
                        throw new IllegalArgumentException("Unknown option " + arg);
                    }
                    if (configGiven) {
                        throw new IllegalArgumentException("Unexpected argument " + arg);
                    }
                    config = arg;
                    configGiven = true;
                }
            }
        }
        return new LaunchOptions(config, Optional.ofNullable(batch), help);
    }

    public static String usage() {
        return String.join(System.lineSeparator(),
                "Usage: java -jar medications-warehouse.jar [options]",
                "  --config, -c <name>  configuration: classpath name without .properties or a file path (default: app)",
                "  --batch, -b <file>   run the commands from <file> instead of reading them from the keyboard",
                "  --help, -h           print this help");
    }

    private static String value(String[] args, int index, String option) {
        if (index >= args.length || args[index].isBlank() || args[index].startsWith("-")) {
            throw new IllegalArgumentException("Option " + option + " needs a value");
        }
        return args[index];
    }
}
