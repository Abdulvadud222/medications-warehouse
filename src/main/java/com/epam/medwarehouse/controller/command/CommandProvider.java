package com.epam.medwarehouse.controller.command;

import com.epam.medwarehouse.controller.argument.CriteriaFactory;
import com.epam.medwarehouse.controller.argument.SearchParameters;
import com.epam.medwarehouse.controller.format.MedicationFormatter;
import com.epam.medwarehouse.service.MedicationService;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Registry of commands, looked up by name. */
public final class CommandProvider {

    private static final int MAX_TYPO_DISTANCE = 2;

    private final Map<String, Command> commands = new LinkedHashMap<>();

    /** Provider with every command of the application, working on the given service. */
    public static CommandProvider defaults(MedicationService service) {
        Objects.requireNonNull(service, "service");
        SearchParameters parameters = SearchParameters.defaults();
        MedicationFormatter formatter = new MedicationFormatter();
        CommandProvider provider = new CommandProvider();
        return provider
                .register(new HelpCommand(provider::all))
                .register(new ListCommand(service, formatter))
                .register(new FindCommand(service, new CriteriaFactory(parameters), formatter))
                .register(new ShowCommand(service, formatter))
                .register(new ExpiredCommand(service, formatter))
                .register(new ExpiringCommand(service, formatter))
                .register(new LowStockCommand(service, formatter))
                .register(new StatsCommand(service, formatter))
                .register(new ParamsCommand(parameters))
                .register(new ExitCommand());
    }

    /**
     * @throws IllegalArgumentException if a command with the same name is already registered
     */
    public CommandProvider register(Command command) {
        Objects.requireNonNull(command, "command");
        String name = command.name().toLowerCase(Locale.ROOT);
        if (commands.putIfAbsent(name, command) != null) {
            throw new IllegalArgumentException("Command '" + name + "' is already registered");
        }
        return this;
    }

    public Optional<Command> find(String name) {
        return name == null ? Optional.empty() : Optional.ofNullable(commands.get(name.toLowerCase(Locale.ROOT)));
    }

    /** Registered commands in registration order. */
    public Collection<Command> all() {
        return Collections.unmodifiableCollection(commands.values());
    }

    /** Closest command name to a mistyped one, if it is close enough to be a typo. */
    public Optional<String> suggest(String name) {
        return commands.keySet().stream()
                .filter(candidate -> distance(candidate, name.toLowerCase(Locale.ROOT)) <= MAX_TYPO_DISTANCE)
                .min(Comparator.comparingInt(candidate -> distance(candidate, name.toLowerCase(Locale.ROOT))));
    }

    /** Levenshtein edit distance. */
    static int distance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + cost);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }
}
