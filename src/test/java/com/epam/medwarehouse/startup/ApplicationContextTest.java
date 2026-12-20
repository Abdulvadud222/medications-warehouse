package com.epam.medwarehouse.startup;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationContextTest {

    @Test
    void returnsComponentsByType() {
        ApplicationContext context = new ApplicationContext().register(CharSequence.class, "text").register(Integer.class, 5);
        assertEquals("text", context.get(CharSequence.class));
        assertEquals(5, context.get(Integer.class));
        assertTrue(context.contains(Integer.class));
        assertFalse(context.contains(Long.class));
    }

    @Test
    void missingAndDuplicateComponentsAreRejected() {
        ApplicationContext context = new ApplicationContext().register(String.class, "a");
        assertThrows(IllegalStateException.class, () -> context.get(Long.class));
        assertThrows(IllegalStateException.class, () -> context.register(String.class, "b"));
        assertThrows(NullPointerException.class, () -> context.register(String.class, null));
    }
}
