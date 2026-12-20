package com.epam.medwarehouse.startup;

/** Prepares the application: reads the settings and assembles the layers. */
public interface Config {

    /**
     * @return context holding at least the {@link com.epam.medwarehouse.view.View} to start
     * @throws ConfigurationException if the configuration is missing or invalid
     */
    ApplicationContext init();
}
