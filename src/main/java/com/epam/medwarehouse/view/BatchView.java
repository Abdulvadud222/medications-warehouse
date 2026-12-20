package com.epam.medwarehouse.view;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.view.validation.InputValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Batch view: runs the commands written in a text file, one per line, and prints each command
 * followed by its result. Blank lines and lines starting with {@code #} are skipped.
 */
public class BatchView extends AbstractTextView {

    private static final String COMMENT = "#";

    private final Path commands;
    private BufferedReader reader;

    public BatchView(Controller controller, ApplicationInfo info, Path commands) {
        this(controller, info, commands, System.out);
    }

    public BatchView(Controller controller, ApplicationInfo info, Path commands, PrintStream out) {
        super(controller, info, InputValidator.defaults(), out);
        this.commands = Objects.requireNonNull(commands, "commands");
    }

    @Override
    protected String readLine() throws IOException {
        if (reader == null) {
            reader = Files.newBufferedReader(commands, StandardCharsets.UTF_8);
        }
        String line;
        do {
            line = reader.readLine();
        } while (line != null && (line.isBlank() || line.strip().startsWith(COMMENT)));
        if (line == null) {
            reader.close();
            return null;
        }
        out().println("> " + line.strip());
        return line;
    }

    @Override
    protected void onEndOfInput() {
        out().println("End of batch file " + commands.getFileName() + ".");
    }
}
