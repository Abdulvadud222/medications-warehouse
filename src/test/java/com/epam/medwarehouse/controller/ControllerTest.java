package com.epam.medwarehouse.controller;

import com.epam.medwarehouse.controller.command.Command;
import com.epam.medwarehouse.controller.command.CommandProvider;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.service.ServiceFixtures;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControllerTest {

    private static final Logger CONTROLLER_LOGGER = Logger.getLogger(ControllerImpl.class.getName());

    private final Controller controller = new ControllerImpl(ServiceFixtures.service());

    @BeforeAll
    static void silenceExpectedFailureLogs() {
        CONTROLLER_LOGGER.setLevel(Level.OFF);
    }

    @AfterAll
    static void restoreLogging() {
        CONTROLLER_LOGGER.setLevel(null);
    }

    private Response run(String line) {
        return controller.execute(Request.of(line));
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {
            "", "   ", "unknown", "find", "find pills", "find tablets colour=red", "find tablets price=abc",
            "find tablets price=10;5", "find tablets price=-1;", "find tablets expiry=2027-13-01",
            "find syrups dosage=500", "find all dosage=500 flavor=cherry", "find tablets rx=maybe",
            "find tablets name=\"open", "find tablets name=", "find tablets =x", "find tablets sort=colour",
            "find tablets order=up", "find tablets syrups", "list tablets name=para", "list pills", "show",
            "show A B", "show TAB-001 x=1", "expiring days=-1", "expiring days=99999", "expiring days=soon",
            "expiring 5", "lowstock threshold=-3", "lowstock x=1", "stats now", "params pills", "exit now",
            "help me", "find injections route=oral", "find all storage=warm"})
    void invalidRequestsGiveErrorsAndKeepTheApplicationRunning(String line) {
        Response response = run(line);
        assertTrue(response.isError(), () -> line + " -> " + response.text());
        assertFalse(response.isExit());
        assertFalse(response.text().isBlank());
    }

    @Test
    void nullRequestIsAnError() {
        assertTrue(controller.execute(null).isError());
    }

    @ParameterizedTest(name = "\"{0}\" finds {1}")
    @CsvSource(delimiter = '|', value = {
            "find tablets name=para                       | TAB-001",
            "find all ingredient=AMOXI                    | TAB-002",
            "find all price=;3                            | TAB-001",
            "find all rx=yes storage=fridge               | INJ-001",
            "find injections route=sc                     | INJ-001",
            "find all volume=50;150                       | SYR-001",
            "find tablets coated=yes dosage=200;300       | TAB-002",
            "find ointments weight=15                     | OIN-001",
            "find syrups flavor=rasp                      | SYR-001",
            "find all country=\"Uzbekistan\"              | TAB-001",
            "find all expiry=;2026-12-31                  | SYR-001",
            "find all quantity=;10 manufacturer=sanofi    | INJ-001",
            "find all id=oin-001                          | OIN-001"})
    void findReturnsTheMatchingMedication(String line, String expectedId) {
        Response response = run(line);
        assertEquals(Response.Status.OK, response.status(), response.text());
        assertTrue(response.text().contains(expectedId), response.text());
        assertTrue(response.text().contains("1 medication found"), response.text());
    }

    @Test
    void findWithoutMatchesSaysSo() {
        Response response = run("find tablets name=nothing");
        assertEquals(Response.Status.OK, response.status());
        assertEquals("No medications found.", response.text());
    }

    @Test
    void listSortsInTheSelectedOrder() {
        String text = run("list all sort=price order=desc").text();
        assertTrue(text.indexOf("INJ-001") < text.indexOf("TAB-002"));
        assertTrue(text.indexOf("TAB-002") < text.indexOf("TAB-001"));
        assertTrue(text.contains("5 medications found"));
        String tablets = run("list tablets").text();
        assertTrue(tablets.contains("2 medications found"));
    }

    @Test
    void showDisplaysDetailsOrNotFound() {
        assertTrue(run("show inj-001").text().contains("Insulin Glargine  [Injection]"));
        assertEquals("No medication with id 'X-1' was found.", run("show X-1").text());
    }

    @Test
    void reportsWork() {
        assertAll(
                () -> assertTrue(run("expired").text().contains("SYR-001")),
                () -> assertTrue(run("expiring days=21").text().contains("TAB-002")),
                () -> assertTrue(run("expiring").text().contains("between 2026-12-20 and 2027-01-19")),
                () -> assertTrue(run("lowstock threshold=8").text().contains("INJ-001")),
                () -> assertTrue(run("lowstock").text().contains("10 or fewer")),
                () -> assertTrue(run("stats").text().contains("total")),
                () -> assertTrue(run("params syrups").text().contains("flavor")),
                () -> assertFalse(run("params syrups").text().contains("dosage")));
    }

    @Test
    void helpListsEveryCommand() {
        String help = run("help").text();
        for (String name : new String[]{"list", "find", "show", "expired", "expiring", "lowstock", "stats", "params", "exit"}) {
            assertTrue(help.contains(name), name);
        }
        assertTrue(help.contains("list [category|all] [sort=<field>] [order=asc|desc]"), "list usage is shown in full");
        assertTrue(help.contains("Sort fields: category, id, name, manufacturer, price, quantity, expiry, value"));
    }

    @Test
    void exitStopsTheApplication() {
        Response response = run("EXIT");
        assertTrue(response.isExit());
        assertEquals("Goodbye!", response.text());
    }

    @Test
    void typoGetsASuggestion() {
        assertTrue(run("lst tablets").text().contains("Did you mean 'list'?"));
    }

    @Test
    void serviceFailureIsReportedWithoutCrashing() {
        Controller broken = new ControllerImpl(ServiceFixtures.serviceWithBrokenSyrups());
        Response response = broken.execute(Request.of("list all"));
        assertTrue(response.isError());
        assertTrue(response.text().startsWith("The inventory data is not available"), response.text());
        assertEquals(Response.Status.OK, broken.execute(Request.of("list tablets")).status(),
                "other categories still work");
    }

    @Test
    void unexpectedExceptionIsReportedWithoutCrashing() {
        CommandProvider provider = new CommandProvider().register(new Command() {
            @Override
            public String name() {
                return "boom";
            }

            @Override
            public String usage() {
                return "boom";
            }

            @Override
            public String description() {
                return "always fails";
            }

            @Override
            public Response execute(ParsedCommand command) {
                throw new IllegalStateException("bug");
            }
        });
        Response response = new ControllerImpl(provider).execute(Request.of("boom"));
        assertTrue(response.isError());
        assertTrue(response.text().contains("Unexpected error"));
    }
}
