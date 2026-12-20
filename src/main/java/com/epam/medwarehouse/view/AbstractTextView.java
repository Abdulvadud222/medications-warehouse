package com.epam.medwarehouse.view;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.controller.Request;
import com.epam.medwarehouse.controller.Response;
import com.epam.medwarehouse.view.validation.InputValidator;
import com.epam.medwarehouse.view.validation.ValidationResult;

import java.io.IOException;
import java.io.PrintStream;
import java.util.Objects;

/**
 * Text based view: prints the start screen, then reads command lines, validates them, sends them to
 * the controller and prints the responses. Subclasses only decide where the lines come from.
 */
public abstract class AbstractTextView implements View {

    private static final String RULE = "=".repeat(64);
    private static final String HELP = "help";

    private final Controller controller;
    private final ApplicationInfo info;
    private final InputValidator validator;
    private final PrintStream out;

    protected AbstractTextView(Controller controller, ApplicationInfo info, InputValidator validator, PrintStream out) {
        this.controller = Objects.requireNonNull(controller, "controller");
        this.info = Objects.requireNonNull(info, "info");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.out = Objects.requireNonNull(out, "out");
    }

    /** Next command line, or {@code null} when the input has ended. */
    protected abstract String readLine() throws IOException;

    /** Called when the input ends without an {@code exit} command. */
    protected abstract void onEndOfInput();

    @Override
    public final void start() {
        printBanner();
        print(controller.execute(Request.of(HELP)));
        try {
            String line;
            while ((line = readLine()) != null) {
                ValidationResult result = validator.validate(line);
                if (result.isBlank()) {
                    continue;
                }
                if (!result.isValid()) {
                    out.println("Input error: " + result.message());
                    out.println();
                    continue;
                }
                Response response = controller.execute(Request.of(result.line()));
                print(response);
                if (response.isExit()) {
                    return;
                }
            }
        } catch (IOException e) {
            throw new ViewException("Unable to read the input", e);
        }
        onEndOfInput();
    }

    @Override
    public void crash() {
        out.println();
        out.println("Sorry, something went wrong and the application has to stop.");
        out.println("The details were written to the log file.");
    }

    protected final PrintStream out() {
        return out;
    }

    private void printBanner() {
        out.println(RULE);
        out.println("  " + info.name() + "  v" + info.version());
        out.println("  Created:   " + info.createdOn());
        out.println("  Developer: " + info.developerName() + " <" + info.developerEmail() + ">");
        out.println(RULE);
        out.println();
    }

    private void print(Response response) {
        out.println(response.isError() ? "Error: " + response.text() : response.text());
        out.println();
    }
}
