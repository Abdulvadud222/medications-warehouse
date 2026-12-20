package com.epam.medwarehouse.view;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.view.validation.InputValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.Charset;

/** Interactive view: commands are typed after a {@code >} prompt. */
public class ConsoleView extends AbstractTextView {

    private static final String PROMPT = "> ";

    private final BufferedReader in;

    /** Console view on the standard input and output. */
    public ConsoleView(Controller controller, ApplicationInfo info) {
        this(controller, info, new InputStreamReader(System.in, Charset.defaultCharset()), System.out);
    }

    /** Console view on arbitrary streams, e.g. strings in tests. */
    public ConsoleView(Controller controller, ApplicationInfo info, Reader in, PrintStream out) {
        super(controller, info, InputValidator.defaults(), out);
        this.in = new BufferedReader(in);
    }

    @Override
    protected String readLine() throws IOException {
        out().print(PROMPT);
        out().flush();
        return in.readLine();
    }

    @Override
    protected void onEndOfInput() {
        out().println();
        out().println("End of input. Goodbye!");
    }
}
