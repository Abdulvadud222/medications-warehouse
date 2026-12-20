package com.epam.medwarehouse.startup;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.controller.ControllerImpl;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.service.ServiceFixtures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReflectiveFactoryTest {

    private final ReflectiveFactory factory = new ReflectiveFactory("com.epam.medwarehouse");
    private final MedicationService service = ServiceFixtures.service();

    @Test
    void createsShortAndFullyQualifiedClassNames() {
        assertInstanceOf(ControllerImpl.class, factory.create("controller.ControllerImpl", Controller.class, service));
        assertInstanceOf(ControllerImpl.class,
                factory.create("com.epam.medwarehouse.controller.ControllerImpl", Controller.class, service));
    }

    @Test
    void unknownClassIsReported() {
        ConfigurationException e = assertThrows(ConfigurationException.class,
                () -> factory.create("controller.Missing", Controller.class, service));
        assertTrue(e.getMessage().contains("controller.Missing"));
    }

    @Test
    void wrongTypeIsReported() {
        ConfigurationException e = assertThrows(ConfigurationException.class,
                () -> factory.create("java.lang.String", Controller.class, service));
        assertTrue(e.getMessage().contains("is not a Controller"));
    }

    @Test
    void missingConstructorIsReported() {
        ConfigurationException e = assertThrows(ConfigurationException.class,
                () -> factory.create("controller.ControllerImpl", Controller.class, "not a service"));
        assertTrue(e.getMessage().contains("no public constructor"));
    }

    @Test
    void constructorFailureIsReported() {
        ConfigurationException e = assertThrows(ConfigurationException.class,
                () -> factory.create("java.lang.Integer", Number.class, "abc"));
        assertTrue(e.getMessage().startsWith("Unable to create java.lang.Integer"));
    }
}
