package com.epam.medwarehouse.startup;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.controller.ControllerImpl;
import com.epam.medwarehouse.controller.Request;
import com.epam.medwarehouse.dao.DaoProvider;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.view.ApplicationInfo;
import com.epam.medwarehouse.view.BatchView;
import com.epam.medwarehouse.view.ConsoleView;
import com.epam.medwarehouse.view.View;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertiesConfigTest {

    private static ApplicationContext init(String config) {
        return new PropertiesConfig(new LaunchOptions(config, Optional.empty(), false)).init();
    }

    @Test
    void assemblesEveryLayer() {
        ApplicationContext context = init("test-app");
        ApplicationInfo info = context.get(ApplicationInfo.class);
        assertEquals(new ApplicationInfo("Test Warehouse", "9.9.9", LocalDate.of(2026, 12, 20), "Test Developer",
                "dev@example.com"), info);
        assertEquals(Category.values().length, context.get(DaoProvider.class).types().size());
        assertInstanceOf(ConsoleView.class, context.get(View.class));
        assertTrue(context.contains(MedicationService.class));
        assertTrue(context.get(Controller.class).execute(Request.of("show TAB-002")).text().contains("Amoxicillin"));
    }

    @Test
    void defaultConfigurationIsValid() {
        ApplicationContext context = init("app");
        assertEquals("Medications Warehouse Search System", context.get(ApplicationInfo.class).name());
        assertTrue(context.get(Controller.class).execute(Request.of("stats")).text().contains("41"));
    }

    @Test
    void batchOptionSelectsTheBatchView() {
        ApplicationContext context = new PropertiesConfig(
                new LaunchOptions("test-app", Optional.of(Path.of("commands.txt")), false)).init();
        assertInstanceOf(BatchView.class, context.get(View.class));
    }

    @Test
    void configurationCanBeAFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("custom.properties");
        try (var in = getClass().getClassLoader().getResourceAsStream("test-app.properties")) {
            Files.copy(in, file);
        }
        assertEquals("9.9.9", init(file.toString()).get(ApplicationInfo.class).version());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
            "configs/none              | was not found",
            "configs/missing-version   | Property 'app.version' is missing",
            "configs/bad-date          | must be a date in yyyy-MM-dd format",
            "configs/bad-format        | Unsupported source.format 'xml'",
            "configs/bad-cache         | must be true or false",
            "configs/unknown-class     | service.impl.NoSuchService",
            "configs/wrong-type        | is not a Controller",
            "configs/missing-source    | Property 'source.ointments' is missing"})
    void invalidConfigurationsAreExplained(String config, String expected) {
        ConfigurationException e = assertThrows(ConfigurationException.class, () -> init(config));
        assertTrue(e.getMessage().contains(expected), e.getMessage());
    }

    @Test
    void missingDataFileDoesNotStopTheApplication() {
        Logger logger = Logger.getLogger(ControllerImpl.class.getName());
        logger.setLevel(Level.OFF);
        try {
            Controller controller = init("configs/missing-data-file").get(Controller.class);
            assertTrue(controller.execute(Request.of("list syrups")).isError());
            assertTrue(controller.execute(Request.of("list tablets")).text().contains("3 medications found"));
        } finally {
            logger.setLevel(null);
        }
    }
}
