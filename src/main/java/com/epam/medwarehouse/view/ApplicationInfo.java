package com.epam.medwarehouse.view;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Information shown when the application starts.
 *
 * @param name           application name
 * @param version        application version
 * @param createdOn      creation date
 * @param developerName  name of the developer
 * @param developerEmail e-mail of the developer
 */
public record ApplicationInfo(String name, String version, LocalDate createdOn, String developerName,
                              String developerEmail) {

    public ApplicationInfo {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(createdOn, "createdOn");
        Objects.requireNonNull(developerName, "developerName");
        Objects.requireNonNull(developerEmail, "developerEmail");
    }
}
