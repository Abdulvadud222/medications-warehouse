package com.epam.medwarehouse.controller.argument;

import com.epam.medwarehouse.controller.command.InvalidCommandException;
import com.epam.medwarehouse.controller.parse.ParsedCommand;
import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.criteria.NameParameter;
import com.epam.medwarehouse.entity.criteria.SearchCriteria;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchParametersTest {

    private final SearchParameters parameters = SearchParameters.defaults();
    private final CriteriaFactory factory = new CriteriaFactory(parameters);

    @ParameterizedTest(name = "{0}={1}")
    @CsvSource(delimiter = '|', value = {
            "id | TAB-001", "name | para", "ingredient | x", "manufacturer | bayer", "country | Germany",
            "price | 1;5", "quantity | ;10", "expiry | 2027-01-01;", "rx | yes", "storage | fridge",
            "dosage | 500", "coated | no", "flavor | cherry", "route | IM", "weight | 15;30", "volume | 100"})
    void everyRegisteredParameterParsesAnExampleValue(String key, String value) throws InvalidCommandException {
        assertTrue(parameters.find(key).orElseThrow().parse(value) != null);
    }

    @Test
    void categoriesAreDerivedFromTheTargetType() {
        assertEquals(EnumSet.allOf(Category.class), parameters.find("price").orElseThrow().categories());
        assertEquals(Set.of(Category.TABLETS), parameters.find("dosage").orElseThrow().categories());
        assertEquals(Set.of(Category.SYRUPS, Category.INJECTIONS), parameters.find("volume").orElseThrow().categories());
        assertEquals("syrups, injections", parameters.find("volume").orElseThrow().categoriesText());
        assertEquals("all", parameters.find("name").orElseThrow().categoriesText());
    }

    @Test
    void applicableParametersPerCategory() {
        List<String> keys = parameters.applicableTo(Category.OINTMENTS).stream().map(SearchParameterSpec::key).toList();
        assertTrue(keys.contains("weight"));
        assertFalse(keys.contains("volume"));
        assertFalse(keys.contains("dosage"));
    }

    @Test
    void invalidValuesMentionTheParameter() {
        InvalidCommandException e = assertThrows(InvalidCommandException.class,
                () -> parameters.find("storage").orElseThrow().parse("warm"));
        assertTrue(e.getMessage().startsWith("Invalid value for 'storage'"));
        assertThrows(InvalidCommandException.class, () -> parameters.find("price").orElseThrow().parse("-5;"));
    }

    @Test
    void duplicatesAndUselessParametersAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> parameters.register("name", Medication.class, "d", "e", ValueParser.text().map(NameParameter::new)));
        assertThrows(IllegalArgumentException.class,
                () -> new SearchParameters().register("x", String.class, "d", "e", ValueParser.text().map(NameParameter::new)));
    }

    @Test
    void lookupIsCaseInsensitive() {
        assertTrue(parameters.find("PRICE").isPresent());
        assertTrue(parameters.find(null).isEmpty());
    }

    private List<SearchCriteria<?>> criteria(String target, String line) throws InvalidCommandException {
        return factory.create(Target.parse(target), ParsedCommand.parse("find " + line).arguments());
    }

    @Test
    void criteriaForAllCategories() throws InvalidCommandException {
        List<SearchCriteria<?>> all = criteria("all", "name=para");
        assertEquals(4, all.size());
        assertTrue(all.get(0).test(Medications.paracetamol()));
    }

    @Test
    void specificParametersNarrowTheCategoriesOfAll() throws InvalidCommandException {
        List<SearchCriteria<?>> liquids = criteria("all", "volume=1;200 rx=yes");
        assertEquals(2, liquids.size());
        assertTrue(liquids.stream().anyMatch(c -> c.test(Medications.insulin())));
    }

    @Test
    void criteriaForOneCategoryRejectsForeignParameters() {
        InvalidCommandException e = assertThrows(InvalidCommandException.class, () -> criteria("syrups", "dosage=5"));
        assertTrue(e.getMessage().contains("does not apply to syrups"));
    }

    @Test
    void incompatibleParametersAreRejected() {
        assertThrows(InvalidCommandException.class, () -> criteria("all", "dosage=5 flavor=x"));
    }

    @Test
    void unknownParametersAreRejected() {
        InvalidCommandException e = assertThrows(InvalidCommandException.class, () -> criteria("all", "colour=red"));
        assertTrue(e.getMessage().contains("colour"));
    }

    @Test
    void targetParsing() throws InvalidCommandException {
        assertTrue(Target.parse("ALL").all());
        assertEquals(Category.SYRUPS, Target.parse("syrup").single());
        assertThrows(InvalidCommandException.class, () -> Target.parse("pills"));
        assertThrows(IllegalArgumentException.class, () -> new Target(Set.of(), false));
    }
}
