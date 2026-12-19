package com.epam.medwarehouse.dao.csv;

import com.epam.medwarehouse.dao.DaoException;
import com.epam.medwarehouse.dao.Source;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Template for sources that read records from a semicolon separated file.
 *
 * <p>File format: the first meaningful line is a header with column names; every next line is one
 * record. Blank lines and lines starting with {@code #} are ignored. Columns are matched by name,
 * so their order in the file does not matter. The location is looked up on the file system first and
 * then on the classpath, so both bundled and external data files can be used.</p>
 *
 * <p>Subclasses declare the columns they need and turn a {@link CsvRecord} into an object.</p>
 *
 * @param <T> type of the records
 */
public abstract class AbstractCsvSource<T> implements Source<T> {

    public static final char DELIMITER = ';';
    private static final String COMMENT = "#";
    private static final char BYTE_ORDER_MARK = '﻿';

    private final String location;
    private final CsvLineParser parser = new CsvLineParser(DELIMITER);

    protected AbstractCsvSource(String location) {
        Objects.requireNonNull(location, "location");
        if (location.isBlank()) {
            throw new IllegalArgumentException("Data file location must not be blank");
        }
        this.location = location.trim();
    }

    /** Names of the columns that must be present in the header. */
    protected abstract List<String> requiredColumns();

    /**
     * Creates an object from one record.
     *
     * @throws IllegalArgumentException if the record contains invalid values
     */
    protected abstract T parse(CsvRecord record);

    /** Identifier of a record, used to detect duplicates within the file. */
    protected abstract String idOf(T item);

    public final String location() {
        return location;
    }

    @Override
    public String description() {
        return location;
    }

    @Override
    public final List<T> load() throws DaoException {
        try (BufferedReader reader = open()) {
            return read(reader);
        } catch (IOException e) {
            throw new DaoException("Unable to read data file '" + location + "': " + e.getMessage(), e);
        }
    }

    private List<T> read(BufferedReader reader) throws IOException, DaoException {
        List<T> items = new ArrayList<>();
        Set<String> ids = new LinkedHashSet<>();
        Map<String, Integer> header = null;
        String line;
        int lineNumber = 0;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (lineNumber == 1 && !line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
                line = line.substring(1);
            }
            if (line.isBlank() || line.strip().startsWith(COMMENT)) {
                continue;
            }
            List<String> values = split(line, lineNumber);
            if (header == null) {
                header = readHeader(values, lineNumber);
                continue;
            }
            T item = parseLine(header, values, lineNumber);
            if (!ids.add(idOf(item).toUpperCase(Locale.ROOT))) {
                throw error(lineNumber, "duplicate id '" + idOf(item) + "'");
            }
            items.add(item);
        }
        if (header == null) {
            throw new DaoException("Data file '" + location + "' is empty: the header line is missing");
        }
        return List.copyOf(items);
    }

    private List<String> split(String line, int lineNumber) throws DaoException {
        try {
            return parser.split(line);
        } catch (IllegalArgumentException e) {
            throw error(lineNumber, e.getMessage());
        }
    }

    private Map<String, Integer> readHeader(List<String> names, int lineNumber) throws DaoException {
        Map<String, Integer> header = new HashMap<>();
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i).toLowerCase(Locale.ROOT);
            if (header.put(name, i) != null) {
                throw error(lineNumber, "column '" + name + "' appears twice in the header");
            }
        }
        List<String> missing = requiredColumns().stream().filter(column -> !header.containsKey(column)).toList();
        if (!missing.isEmpty()) {
            throw error(lineNumber, "header lacks required column(s) " + missing);
        }
        return header;
    }

    private T parseLine(Map<String, Integer> header, List<String> values, int lineNumber) throws DaoException {
        if (values.size() != header.size()) {
            throw error(lineNumber, "expected " + header.size() + " values but found " + values.size());
        }
        try {
            return parse(new CsvRecord(header, values));
        } catch (IllegalArgumentException e) {
            throw error(lineNumber, e.getMessage());
        }
    }

    private DaoException error(int lineNumber, String problem) {
        return new DaoException("Invalid data in '" + location + "', line " + lineNumber + ": " + problem);
    }

    private BufferedReader open() throws DaoException {
        Path path = toPath(location);
        try {
            if (path != null && Files.isRegularFile(path)) {
                return Files.newBufferedReader(path, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new DaoException("Unable to open data file '" + location + "': " + e.getMessage(), e);
        }
        InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(location);
        if (stream == null) {
            throw new DaoException("Data file '" + location + "' was not found on disk or on the classpath");
        }
        return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    private static Path toPath(String location) {
        try {
            return Path.of(location);
        } catch (InvalidPathException e) {
            return null;
        }
    }
}
