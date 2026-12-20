package com.epam.medwarehouse.startup;

import com.epam.medwarehouse.controller.Controller;
import com.epam.medwarehouse.dao.CachingSource;
import com.epam.medwarehouse.dao.DaoProvider;
import com.epam.medwarehouse.dao.MedicationDao;
import com.epam.medwarehouse.dao.Source;
import com.epam.medwarehouse.dao.SourceBackedDao;
import com.epam.medwarehouse.dao.csv.CsvSources;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.service.MedicationService;
import com.epam.medwarehouse.view.ApplicationInfo;
import com.epam.medwarehouse.view.BatchView;
import com.epam.medwarehouse.view.View;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

/**
 * Builds the application from a properties file. Layer implementations are named in the file and
 * created by {@link ReflectiveFactory}; every layer receives the layer below through its constructor.
 *
 * <pre>
 * base = com.epam.medwarehouse
 * view = view.ConsoleView
 * controller = controller.ControllerImpl
 * service = service.impl.MedicationServiceImpl
 * source.format = csv
 * dao.cache = true
 * source.tablets = data/tablets.csv   (one entry per category)
 * </pre>
 */
public class PropertiesConfig implements Config {

    private static final String EXTENSION = ".properties";
    private static final String SUPPORTED_FORMAT = "csv";

    private final LaunchOptions options;

    public PropertiesConfig(LaunchOptions options) {
        this.options = Objects.requireNonNull(options, "options");
    }

    @Override
    public ApplicationContext init() {
        Settings settings = new Settings(options.configName(), load(options.configName()));
        ReflectiveFactory factory = new ReflectiveFactory(settings.required("base"));

        ApplicationInfo info = applicationInfo(settings);
        DaoProvider daoProvider = daoProvider(settings);
        MedicationService service = factory.create(settings.required("service"), MedicationService.class, daoProvider);
        Controller controller = factory.create(settings.required("controller"), Controller.class, service);
        View view = options.batchFile()
                .<View>map(file -> new BatchView(controller, info, file))
                .orElseGet(() -> factory.create(settings.required("view"), View.class, controller, info));

        return new ApplicationContext()
                .register(ApplicationInfo.class, info)
                .register(DaoProvider.class, daoProvider)
                .register(MedicationService.class, service)
                .register(Controller.class, controller)
                .register(View.class, view);
    }

    private static ApplicationInfo applicationInfo(Settings settings) {
        return new ApplicationInfo(settings.required("app.name"), settings.required("app.version"),
                settings.date("app.created"), settings.required("developer.name"), settings.required("developer.email"));
    }

    private static DaoProvider daoProvider(Settings settings) {
        String format = settings.required("source.format").toLowerCase(Locale.ROOT);
        if (!SUPPORTED_FORMAT.equals(format)) {
            throw new ConfigurationException("Unsupported source.format '" + format + "' in " + settings.name()
                    + ". Supported formats: " + SUPPORTED_FORMAT);
        }
        boolean cache = settings.flag("dao.cache");
        List<MedicationDao<?>> daos = new ArrayList<>();
        for (Category category : Category.values()) {
            String location = settings.required("source." + category.alias());
            daos.add(dao(CsvSources.forCategory(category, location), cache));
        }
        return DaoProvider.of(daos);
    }

    private static <M extends Medication<?>> MedicationDao<M> dao(Source<M> source, boolean cache) {
        return new SourceBackedDao<>(cache ? new CachingSource<>(source) : source);
    }

    private static Properties load(String name) {
        Properties properties = new Properties();
        try (Reader reader = open(name)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new ConfigurationException("Unable to read configuration '" + name + "': " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new ConfigurationException("Configuration '" + name + "' is malformed: " + e.getMessage(), e);
        }
        return properties;
    }

    private static Reader open(String name) throws IOException {
        Path file = toPath(name);
        if (file != null && Files.isRegularFile(file)) {
            return Files.newBufferedReader(file, StandardCharsets.UTF_8);
        }
        String resource = name.endsWith(EXTENSION) ? name : name + EXTENSION;
        InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource);
        if (stream == null) {
            throw new ConfigurationException("Configuration '" + name + "' was not found (looked for the file "
                    + name + " and the classpath resource " + resource + ")");
        }
        return new InputStreamReader(stream, StandardCharsets.UTF_8);
    }

    private static Path toPath(String name) {
        try {
            return Path.of(name);
        } catch (InvalidPathException e) {
            return null;
        }
    }

    /** Typed access to the properties with clear messages for missing or invalid values. */
    private record Settings(String name, Properties properties) {

        String required(String key) {
            String value = properties.getProperty(key);
            if (value == null || value.isBlank()) {
                throw new ConfigurationException("Property '" + key + "' is missing in configuration '" + name + "'");
            }
            return value.trim();
        }

        LocalDate date(String key) {
            String value = required(key);
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                throw new ConfigurationException("Property '" + key + "' must be a date in yyyy-MM-dd format, but was '"
                        + value + "'", e);
            }
        }

        boolean flag(String key) {
            String value = required(key).toLowerCase(Locale.ROOT);
            return switch (value) {
                case "true" -> true;
                case "false" -> false;
                default -> throw new ConfigurationException("Property '" + key + "' must be true or false, but was '"
                        + value + "'");
            };
        }
    }
}
