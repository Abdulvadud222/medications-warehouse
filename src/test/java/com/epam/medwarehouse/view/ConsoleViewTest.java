package com.epam.medwarehouse.view;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleViewTest {

    private String run(String input) {
        ViewFixtures.Output output = new ViewFixtures.Output();
        new ConsoleView(ViewFixtures.controller(), ViewFixtures.INFO, new StringReader(input), output.stream()).start();
        return output.text();
    }

    @Test
    void startScreenShowsAppInfoAndMenu() {
        String text = run("exit\n");
        assertAll(
                () -> assertTrue(text.contains("Medications Warehouse Search System  v1.0.0")),
                () -> assertTrue(text.contains("Created:   2026-12-20")),
                () -> assertTrue(text.contains("Developer: Test Developer <dev@example.com>")),
                () -> assertTrue(text.contains("Available commands:")),
                () -> assertTrue(text.trim().endsWith("Goodbye!")));
    }

    @Test
    void executesCommandsUntilExit() {
        String text = run("find tablets name=para\n\nshow INJ-001\nexit\nlist all\n");
        assertTrue(text.contains("1 medication found"));
        assertTrue(text.contains("Insulin Glargine  [Injection]"));
        assertFalse(text.contains("5 medications found"), "commands after exit are not executed");
    }

    @Test
    void errorsAreShownAndTheLoopContinues() {
        String text = run("find pills\nfind tablets price=x\nstats\nexit\n");
        assertTrue(text.contains("Error: Unknown category 'pills'"));
        assertTrue(text.contains("Error: Invalid value for 'price'"));
        assertTrue(text.contains("Inventory on"));
    }

    @Test
    void clientSideValidationRejectsMalformedInputBeforeTheController() {
        String text = run("find all name=\"open\n123\nexit\n");
        assertTrue(text.contains("Input error: a double quote is not closed"));
        assertTrue(text.contains("Input error: a command must start with a command word"));
    }

    @Test
    void endOfInputEndsTheLoopGracefully() {
        String text = run("stats\n");
        assertTrue(text.trim().endsWith("End of input. Goodbye!"));
    }

    @Test
    void unreadableInputBecomesViewException() {
        Reader broken = new Reader() {
            @Override
            public int read(char[] buffer, int offset, int length) throws IOException {
                throw new IOException("device error");
            }

            @Override
            public void close() {
            }
        };
        ConsoleView view = new ConsoleView(ViewFixtures.controller(), ViewFixtures.INFO, broken,
                new ViewFixtures.Output().stream());
        assertThrows(ViewException.class, view::start);
    }

    @Test
    void crashPrintsAFriendlyMessage() {
        ViewFixtures.Output output = new ViewFixtures.Output();
        new ConsoleView(ViewFixtures.controller(), ViewFixtures.INFO, new StringReader(""), output.stream()).crash();
        assertTrue(output.text().contains("Sorry, something went wrong"));
    }
}
