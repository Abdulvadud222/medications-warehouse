package com.epam.medwarehouse.controller.parse;

import com.epam.medwarehouse.controller.argument.ValueParser;
import com.epam.medwarehouse.controller.command.InvalidCommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParsingTest {

    private final CommandTokenizer tokenizer = new CommandTokenizer();

    @Test
    void tokensAreSeparatedByAnyWhitespace() throws InvalidCommandException {
        assertEquals(List.of("find", "tablets", "price=1;5"), tokenizer.tokenize("  find\ttablets   price=1;5 "));
    }

    @Test
    void quotedTextStaysTogetherWithoutQuotes() throws InvalidCommandException {
        assertEquals(List.of("find", "all", "name=Vitamin C 1000"), tokenizer.tokenize("find all name=\"Vitamin C 1000\""));
        assertEquals(List.of("show", "TAB 1"), tokenizer.tokenize("show \"TAB 1\""));
        assertEquals(List.of("x", ""), tokenizer.tokenize("x \"\""));
    }

    @Test
    void unclosedQuoteIsRejected() {
        assertThrows(InvalidCommandException.class, () -> tokenizer.tokenize("find all name=\"vitamin"));
    }

    @Test
    void commandIsSplitIntoNamePositionalAndArguments() throws InvalidCommandException {
        ParsedCommand command = ParsedCommand.parse("FIND tablets Name=para PRICE=1;5");
        assertEquals("find", command.name());
        assertEquals(List.of("tablets"), command.positional());
        assertEquals(Map.of("name", "para", "price", "1;5"), command.arguments().asMap());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "find =5", "find all price=", "find all 1abc=2", "find all price=1 price=2",
            "find all na-me=x"})
    void malformedCommandsAreRejected(String line) {
        assertThrows(InvalidCommandException.class, () -> ParsedCommand.parse(line));
    }

    @Test
    void argumentsProvideTypedValuesWithDefaults() throws InvalidCommandException {
        Arguments arguments = ParsedCommand.parse("expiring days=45").arguments();
        assertEquals(45, arguments.get("days", ValueParser.integer(), 30));
        assertEquals(7, arguments.get("other", ValueParser.integer(), 7));
        InvalidCommandException e = assertThrows(InvalidCommandException.class,
                () -> ParsedCommand.parse("expiring days=soon").arguments().get("days", ValueParser.integer(), 30));
        assertTrue(e.getMessage().contains("'days'"));
    }

    @Test
    void withoutRemovesKeysAndKeepsOrder() throws InvalidCommandException {
        Arguments arguments = ParsedCommand.parse("find all sort=price b=1 a=2").arguments().without(Set.of("sort"));
        assertEquals(List.of("b", "a"), List.copyOf(arguments.keys()));
        assertTrue(Arguments.empty().isEmpty());
    }
}
