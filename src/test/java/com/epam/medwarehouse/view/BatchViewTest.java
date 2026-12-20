package com.epam.medwarehouse.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchViewTest {

    @TempDir
    Path dir;

    private String run(String commands) throws IOException {
        Path file = dir.resolve("commands.txt");
        Files.writeString(file, commands);
        ViewFixtures.Output output = new ViewFixtures.Output();
        new BatchView(ViewFixtures.controller(), ViewFixtures.INFO, file, output.stream()).start();
        return output.text();
    }

    @Test
    void echoesAndExecutesEveryCommand() throws IOException {
        String text = run("# demo\nfind syrups flavor=rasp\n\n   lowstock threshold=8\n");
        assertTrue(text.contains("> find syrups flavor=rasp"));
        assertTrue(text.contains("SYR-001"));
        assertTrue(text.contains("> lowstock threshold=8"));
        assertFalse(text.contains("> # demo"), "comments are skipped");
        assertTrue(text.trim().endsWith("End of batch file commands.txt."));
    }

    @Test
    void stopsAtExit() throws IOException {
        String text = run("exit\nstats\n");
        assertTrue(text.trim().endsWith("Goodbye!"));
        assertFalse(text.contains("Inventory on"));
    }

    @Test
    void missingFileBecomesViewException() {
        BatchView view = new BatchView(ViewFixtures.controller(), ViewFixtures.INFO, dir.resolve("missing.txt"),
                new ViewFixtures.Output().stream());
        assertThrows(ViewException.class, view::start);
    }
}
