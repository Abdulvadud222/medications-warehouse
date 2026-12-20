package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.entity.AdministrationRoute;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.StorageCondition;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.entity.VolumeMeasured;
import com.epam.medwarehouse.entity.criteria.ActiveIngredientParameter;
import com.epam.medwarehouse.entity.criteria.CoatedParameter;
import com.epam.medwarehouse.entity.criteria.CountryParameter;
import com.epam.medwarehouse.entity.criteria.DosageParameter;
import com.epam.medwarehouse.entity.criteria.ExpiryDateParameter;
import com.epam.medwarehouse.entity.criteria.FlavorParameter;
import com.epam.medwarehouse.entity.criteria.IdParameter;
import com.epam.medwarehouse.entity.criteria.ManufacturerParameter;
import com.epam.medwarehouse.entity.criteria.NameParameter;
import com.epam.medwarehouse.entity.criteria.Parameter;
import com.epam.medwarehouse.entity.criteria.PrescriptionParameter;
import com.epam.medwarehouse.entity.criteria.PriceParameter;
import com.epam.medwarehouse.entity.criteria.QuantityParameter;
import com.epam.medwarehouse.entity.criteria.Range;
import com.epam.medwarehouse.entity.criteria.RouteParameter;
import com.epam.medwarehouse.entity.criteria.StorageParameter;
import com.epam.medwarehouse.entity.criteria.VolumeParameter;
import com.epam.medwarehouse.entity.criteria.WeightParameter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static com.epam.medwarehouse.controller.argument.ValueParser.bool;
import static com.epam.medwarehouse.controller.argument.ValueParser.date;
import static com.epam.medwarehouse.controller.argument.ValueParser.decimal;
import static com.epam.medwarehouse.controller.argument.ValueParser.integer;
import static com.epam.medwarehouse.controller.argument.ValueParser.range;
import static com.epam.medwarehouse.controller.argument.ValueParser.text;

/** Registry of the search arguments understood by the {@code find} command. */
public final class SearchParameters {

    private final Map<String, SearchParameterSpec> specs = new LinkedHashMap<>();

    /** Registry with every search argument of the application. */
    public static SearchParameters defaults() {
        return new SearchParameters()
                .register("id", Medication.class, "exact medication id", "id=TAB-001",
                        text().map(IdParameter::new))
                .register("name", Medication.class, "part of the trade name", "name=\"vitamin c\"",
                        text().map(NameParameter::new))
                .register("ingredient", Medication.class, "part of the active ingredient", "ingredient=paracetamol",
                        text().map(ActiveIngredientParameter::new))
                .register("manufacturer", Medication.class, "part of the manufacturer name", "manufacturer=bayer",
                        text().map(ManufacturerParameter::new))
                .register("country", Medication.class, "country of the manufacturer", "country=germany",
                        text().map(CountryParameter::new))
                .register("price", Medication.class, "price of a package", "price=2;10  price=;5",
                        range(decimal()).map(PriceParameter::new))
                .register("quantity", Medication.class, "packages in stock", "quantity=;20",
                        range(integer()).map(QuantityParameter::new))
                .register("expiry", Medication.class, "expiry date (yyyy-MM-dd)", "expiry=2027-01-01;2027-06-30",
                        range(date()).map(ExpiryDateParameter::new))
                .register("rx", Medication.class, "prescription required (yes/no)", "rx=no",
                        bool().map(PrescriptionParameter::new))
                .register("storage", Medication.class, "storage condition (" + StorageCondition.codes() + ")",
                        "storage=fridge", text().map(StorageCondition::parse).map(StorageParameter::new))
                .register("dosage", Tablet.class, "dosage of one tablet, mg", "dosage=500  dosage=100;400",
                        range(integer()).map(DosageParameter::new))
                .register("coated", Tablet.class, "coated tablets (yes/no)", "coated=yes",
                        bool().map(CoatedParameter::new))
                .register("flavor", Syrup.class, "part of the flavor", "flavor=cherry",
                        text().map(FlavorParameter::new))
                .register("route", Injection.class, "administration route (" + AdministrationRoute.codes() + ")",
                        "route=IM", text().map(AdministrationRoute::parse).map(RouteParameter::new))
                .register("weight", Ointment.class, "weight of a tube, g", "weight=15;30",
                        range(integer()).map(WeightParameter::new))
                .register("volume", VolumeMeasured.class, "volume of a bottle or ampoule, ml", "volume=50;200",
                        range(integer()).map(SearchParameters::volume));
    }

    private static Parameter<?> volume(Range<Integer> range) {
        return new VolumeParameter<>(range);
    }

    /**
     * Adds an argument.
     *
     * @throws IllegalArgumentException if the key is already registered
     */
    public SearchParameters register(String key, Class<?> target, String description, String example,
                                     ValueParser<? extends Parameter<?>> parser) {
        SearchParameterSpec spec = SearchParameterSpec.of(key, target, description, example, parser);
        if (specs.putIfAbsent(spec.key(), spec) != null) {
            throw new IllegalArgumentException("Search parameter '" + key + "' is already registered");
        }
        return this;
    }

    public Optional<SearchParameterSpec> find(String key) {
        return key == null ? Optional.empty() : Optional.ofNullable(specs.get(key.toLowerCase(Locale.ROOT)));
    }

    public List<SearchParameterSpec> all() {
        return List.copyOf(specs.values());
    }

    public List<SearchParameterSpec> applicableTo(Category category) {
        return specs.values().stream().filter(spec -> spec.appliesTo(category)).toList();
    }
}
