package com.epam.medwarehouse.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Opens UTF-8 text by location: a file on disk is preferred, otherwise a classpath resource with that
 * name is used. Lets the application ship default files in the jar while still accepting external ones.
 */
public final class TextResources {

    private TextResources() {
    }

    /**
     * @return a reader, or empty when there is neither such a file nor such a resource
     * @throws IOException if the file exists but cannot be opened
     */
    public static Optional<BufferedReader> open(String location) throws IOException {
        Optional<Path> file = existingFile(location);
        if (file.isPresent()) {
            return Optional.of(Files.newBufferedReader(file.get(), StandardCharsets.UTF_8));
        }
        InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(location);
        return Optional.ofNullable(stream)
                .map(in -> new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
    }

    private static Optional<Path> existingFile(String location) {
        Path path;
        try {
            path = Path.of(location);
        } catch (InvalidPathException notAFilePath) {
            // Text such as "data/x.csv" on every OS is a valid path; anything else can only name a resource.
            return Optional.empty();
        }
        return Files.isRegularFile(path) ? Optional.of(path) : Optional.empty();
    }
}
