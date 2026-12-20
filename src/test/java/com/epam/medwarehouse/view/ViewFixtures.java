package com.epam.medwarehouse.view;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.controller.ControllerImpl;
import com.epam.medwarehouse.service.ServiceFixtures;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

final class ViewFixtures {

    static final ApplicationInfo INFO = new ApplicationInfo("Medications Warehouse Search System", "1.0.0",
            LocalDate.of(2026, 12, 20), "Test Developer", "dev@example.com");

    private ViewFixtures() {
    }

    static Controller controller() {
        return new ControllerImpl(ServiceFixtures.service());
    }

    /** Collects everything printed to a stream. */
    static final class Output {
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        private final PrintStream stream = new PrintStream(bytes, true, StandardCharsets.UTF_8);

        PrintStream stream() {
            return stream;
        }

        String text() {
            return bytes.toString(StandardCharsets.UTF_8);
        }
    }
}
