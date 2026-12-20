package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.service.ServiceFixtures;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandProviderTest {

    private final CommandProvider provider = CommandProvider.defaults(ServiceFixtures.service());

    @Test
    void containsEveryCommandInMenuOrder() {
        assertEquals(List.of("help", "list", "find", "show", "expired", "expiring", "lowstock", "stats", "params", "exit"),
                provider.all().stream().map(Command::name).toList());
    }

    @Test
    void lookupIsCaseInsensitive() {
        assertTrue(provider.find("FIND").isPresent());
        assertTrue(provider.find("nope").isEmpty());
        assertTrue(provider.find(null).isEmpty());
    }

    @Test
    void duplicateNamesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> provider.register(new ExitCommand()));
    }

    @Test
    void suggestsTheClosestCommandForTypos() {
        assertEquals(Optional.of("find"), provider.suggest("fnd"));
        assertEquals(Optional.of("stats"), provider.suggest("STAT"));
        assertEquals(Optional.empty(), provider.suggest("completely-different"));
    }

    @Test
    void editDistance() {
        assertEquals(0, CommandProvider.distance("abc", "abc"));
        assertEquals(1, CommandProvider.distance("abc", "ab"));
        assertEquals(3, CommandProvider.distance("", "abc"));
        assertEquals(2, CommandProvider.distance("list", "lsit"));
    }

    @Test
    void menuIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> provider.all().clear());
    }
}
