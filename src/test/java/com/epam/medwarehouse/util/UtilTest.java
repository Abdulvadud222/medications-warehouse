package com.epam.medwarehouse.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilTest {

    @Test
    void enumLookupIgnoresCaseAndSpaces() {
        assertEquals(Optional.of(DayOfWeek.MONDAY), EnumLookup.find(DayOfWeek.class, " monday ", DayOfWeek::name));
        assertEquals(Optional.of(DayOfWeek.FRIDAY),
                EnumLookup.find(DayOfWeek.class, "5", DayOfWeek::name, day -> String.valueOf(day.getValue())));
        assertTrue(EnumLookup.find(DayOfWeek.class, "someday", DayOfWeek::name).isEmpty());
        assertTrue(EnumLookup.find(DayOfWeek.class, null, DayOfWeek::name).isEmpty());
    }

    @Test
    void enumLookupJoinsNames() {
        assertEquals("1|2|3|4|5|6|7", EnumLookup.join(DayOfWeek.class, day -> String.valueOf(day.getValue()), "|"));
    }

    @Test
    void textResourcesPreferFilesOnDisk(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("note.txt");
        Files.writeString(file, "from disk");
        try (BufferedReader reader = TextResources.open(file.toString()).orElseThrow()) {
            assertEquals("from disk", reader.readLine());
        }
    }

    @Test
    void textResourcesFallBackToTheClasspath() throws IOException {
        try (BufferedReader reader = TextResources.open("test-app.properties").orElseThrow()) {
            assertTrue(reader.readLine().startsWith("app.name"));
        }
    }

    @Test
    void missingTextResourceGivesEmptyResult() throws IOException {
        assertTrue(TextResources.open("no/such/resource.txt").isEmpty());
        assertTrue(TextResources.open("bad\u0000path").isEmpty());
    }
}
