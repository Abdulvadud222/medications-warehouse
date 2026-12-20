package com.epam.medwarehouse.startup;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Creates objects from class names written in the configuration, passing their dependencies to a
 * matching public constructor (constructor injection through the Reflection API).
 */
public final class ReflectiveFactory {

    private final String basePackage;

    /**
     * @param basePackage package prepended to short class names, e.g. {@code com.epam.medwarehouse}
     */
    public ReflectiveFactory(String basePackage) {
        this.basePackage = Objects.requireNonNull(basePackage, "basePackage");
    }

    /**
     * Instantiates {@code className}, which must implement {@code type}, using the public constructor
     * whose parameters accept exactly the given dependencies.
     *
     * @throws ConfigurationException if the class is missing, has the wrong type or cannot be created
     */
    public <T> T create(String className, Class<T> type, Object... dependencies) {
        Class<?> implementation = load(className);
        if (!type.isAssignableFrom(implementation)) {
            throw new ConfigurationException("Class " + implementation.getName() + " is not a " + type.getSimpleName());
        }
        Constructor<?> constructor = Arrays.stream(implementation.getConstructors())
                .filter(candidate -> accepts(candidate, dependencies))
                .findFirst()
                .orElseThrow(() -> new ConfigurationException("Class " + implementation.getName()
                        + " has no public constructor accepting (" + describe(dependencies) + ")"));
        try {
            return type.cast(constructor.newInstance(dependencies));
        } catch (InvocationTargetException e) {
            throw new ConfigurationException("Unable to create " + implementation.getName() + ": "
                    + e.getCause().getMessage(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new ConfigurationException("Unable to create " + implementation.getName() + ": " + e.getMessage(), e);
        }
    }

    private Class<?> load(String className) {
        Objects.requireNonNull(className, "className");
        String name = className.trim();
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException notQualified) {
            try {
                return Class.forName(basePackage + "." + name);
            } catch (ClassNotFoundException e) {
                throw new ConfigurationException("Class '" + name + "' was not found (also tried "
                        + basePackage + "." + name + ")", e);
            }
        }
    }

    private static boolean accepts(Constructor<?> constructor, Object[] dependencies) {
        Class<?>[] parameters = constructor.getParameterTypes();
        if (parameters.length != dependencies.length) {
            return false;
        }
        for (int i = 0; i < parameters.length; i++) {
            if (!parameters[i].isInstance(dependencies[i])) {
                return false;
            }
        }
        return true;
    }

    private static String describe(Object[] dependencies) {
        return Arrays.stream(dependencies).map(d -> d.getClass().getSimpleName()).collect(Collectors.joining(", "));
    }
}
