package com.epam.medwarehouse.startup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Type-safe container of the application components, keyed by their interface. It replaces the
 * copy-pasted singleton factories ({@code ViewFactory}, {@code ControllerFactory},
 * {@code ServiceFactory}...) with one generic solution.
 */
public final class ApplicationContext {

    private final Map<Class<?>, Object> components = new LinkedHashMap<>();

    /**
     * @throws IllegalStateException if a component of the type is already registered
     */
    public <T> ApplicationContext register(Class<T> type, T component) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(component, "component");
        if (components.putIfAbsent(type, type.cast(component)) != null) {
            throw new IllegalStateException("A component of type " + type.getSimpleName() + " is already registered");
        }
        return this;
    }

    /**
     * @throws IllegalStateException if no component of the type is registered
     */
    public <T> T get(Class<T> type) {
        Object component = components.get(Objects.requireNonNull(type, "type"));
        if (component == null) {
            throw new IllegalStateException("No component of type " + type.getSimpleName() + " is registered");
        }
        return type.cast(component);
    }

    public boolean contains(Class<?> type) {
        return components.containsKey(type);
    }
}
