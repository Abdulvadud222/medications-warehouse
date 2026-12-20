package com.epam.medwarehouse.startup;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** End-to-end runs of the whole application in batch mode. */
class LauncherTest {

    private static final Logger ROOT = Logger.getLogger("");

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
    private PrintStream originalOut;
    private Level originalLevel;

    @TempDir
    Path dir;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        System.setOut(out);
        originalLevel = ROOT.getLevel();
        ROOT.setLevel(Level.OFF);
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
        ROOT.setLevel(originalLevel);
    }

    private String output() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private Path commands(String text) throws IOException {
        Path file = dir.resolve("commands.txt");
        Files.writeString(file, text);
        return file;
    }

    @Test
    void runsTheWholeApplicationInBatchMode() throws IOException {
        Path file = commands("find all ingredient=amoxicillin sort=price\nshow INJ-001\nfind pills\nexit\n");
        int code = new Launcher(out).run("--config", "test-app", "--batch", file.toString());
        String text = output();
        assertEquals(Launcher.OK, code);
        assertTrue(text.contains("Test Warehouse  v9.9.9"));
        assertTrue(text.contains("Developer: Test Developer <dev@example.com>"));
        assertTrue(text.contains("Available commands:"));
        assertTrue(text.contains("2 medications found"));
        assertTrue(text.contains("Insulin Glargine  [Injection]"));
        assertTrue(text.contains("Error: Unknown category 'pills'"));
        assertTrue(text.trim().endsWith("Goodbye!"));
    }

    @Test
    void helpPrintsUsage() {
        assertEquals(Launcher.OK, new Launcher(out).run("--help"));
        assertTrue(output().contains("Usage:"));
    }

    @Test
    void invalidArgumentsPrintUsage() {
        assertEquals(Launcher.USAGE_ERROR, new Launcher(out).run("--wrong"));
        assertTrue(output().contains("Unknown option --wrong"));
        assertTrue(output().contains("Usage:"));
    }

    @Test
    void configurationErrorsAreExplained() {
        assertEquals(Launcher.CONFIGURATION_ERROR, new Launcher(out).run("--config", "configs/bad-format"));
        assertTrue(output().contains("Configuration error: Unsupported source.format 'xml'"));
    }

    @Test
    void unexpectedFailuresCrashGracefully() {
        int code = new Launcher(out).run("--config", "test-app", "--batch", dir.resolve("missing.txt").toString());
        assertEquals(Launcher.FAILURE, code);
        assertTrue(output().contains("Sorry, something went wrong"));
    }

    @Test
    void loggingGoesToAFile() throws IOException {
        Path log = dir.resolve("logs/test.log");
        assertTrue(LoggingInitializer.init(log));
        Logger.getLogger("test").severe("written to file");
        for (var handler : ROOT.getHandlers()) {
            handler.flush();
        }
        assertTrue(Files.readString(log).contains("written to file"));
        for (var handler : ROOT.getHandlers()) {
            ROOT.removeHandler(handler);
            handler.close();
        }
    }
}
