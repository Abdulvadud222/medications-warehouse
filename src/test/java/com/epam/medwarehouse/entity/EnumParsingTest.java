package com.epam.medwarehouse.entity;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnumParsingTest {

    @ParameterizedTest
    @CsvSource({"tablets, TABLETS", "Tablet, TABLETS", "SYRUPS, SYRUPS", " injection , INJECTIONS", "ointments, OINTMENTS"})
    void categoryIsFoundByAliasOrSingularName(String text, Category expected) {
        assertEquals(Optional.of(expected), Category.fromAlias(text));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"all", "pills", "tablets2"})
    void unknownCategoryGivesEmptyResult(String text) {
        assertTrue(Category.fromAlias(text).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"room, ROOM", "FRIDGE, FRIDGE", " frozen , FROZEN"})
    void storageConditionIsParsed(String text, StorageCondition expected) {
        assertEquals(expected, StorageCondition.parse(text));
    }

    @ParameterizedTest
    @CsvSource({"IV, INTRAVENOUS", "im, INTRAMUSCULAR", "subcutaneous, SUBCUTANEOUS"})
    void routeIsParsedFromCodeOrName(String text, AdministrationRoute expected) {
        assertEquals(expected, AdministrationRoute.parse(text));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"warm", "oral"})
    void unknownEnumValuesAreRejectedWithAHelpfulMessage(String text) {
        IllegalArgumentException storage = assertThrows(IllegalArgumentException.class, () -> StorageCondition.parse(text));
        assertTrue(storage.getMessage().contains("room, fridge, frozen"));
        IllegalArgumentException route = assertThrows(IllegalArgumentException.class, () -> AdministrationRoute.parse(text));
        assertTrue(route.getMessage().contains("IV, IM, SC"));
    }
}
