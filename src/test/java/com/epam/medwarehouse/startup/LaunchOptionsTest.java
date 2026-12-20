package com.epam.medwarehouse.startup;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaunchOptionsTest {

    @Test
    void defaults() {
        LaunchOptions options = LaunchOptions.parse();
        assertEquals("app", options.configName());
        assertEquals(Optional.empty(), options.batchFile());
        assertFalse(options.help());
    }

    @Test
    void parsesEveryOption() {
        LaunchOptions options = LaunchOptions.parse("--config", "custom", "--batch", "cmds.txt", "--help");
        assertEquals("custom", options.configName());
        assertEquals(Optional.of(Path.of("cmds.txt")), options.batchFile());
        assertTrue(options.help());
        assertEquals("other", LaunchOptions.parse("other").configName());
        assertEquals(Optional.of(Path.of("x")), LaunchOptions.parse("-b", "x", "-c", "y").batchFile());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"--batch", "--config", "--unknown", "a b", "--config x y", "-b x -b y",
            "--batch --help"})
    void invalidArgumentsAreRejected(String args) {
        assertThrows(IllegalArgumentException.class, () -> LaunchOptions.parse(args.split(" ")));
    }

    @Test
    void usageMentionsTheOptions() {
        assertTrue(LaunchOptions.usage().contains("--batch"));
        assertTrue(LaunchOptions.usage().contains("--config"));
    }
}
