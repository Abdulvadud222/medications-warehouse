package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.Category;
import com.epam.medwarehouse.entity.Medication;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;
import com.epam.medwarehouse.entity.VolumeMeasured;
import com.epam.medwarehouse.testdata.Medications;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchCriteriaTest {

    @Test
    void emptyCriteriaMatchesEveryMedicationOfItsType() {
        SearchCriteria<Tablet> criteria = SearchCriteria.of(Tablet.class);
        assertTrue(criteria.test(Medications.paracetamol()));
        assertFalse(criteria.test(Medications.ambroxol()), "other categories never match");
        assertFalse(criteria.test(null));
    }

    @Test
    void allParametersMustMatch() {
        SearchCriteria<Tablet> criteria = SearchCriteria.of(Tablet.class)
                .add(new NameParameter("para"))
                .add(new DosageParameter(Range.exactly(500)));
        assertTrue(criteria.test(Medications.paracetamol()));

        criteria.add(new PriceParameter(Range.atLeast(BigDecimal.TEN)));
        assertFalse(criteria.test(Medications.paracetamol()));
    }

    @Test
    void commonParametersCanBeAddedToAnyCategory() {
        for (Category category : Category.values()) {
            SearchCriteria<? extends Medication<?>> criteria = SearchCriteria.forCategory(category);
            criteria.add(new NameParameter("x"));
            assertEquals(category.type(), criteria.type());
            assertEquals(1, criteria.parameters().size());
        }
    }

    @Test
    void runtimeTypedParameterIsAcceptedWhenTheTargetFits() {
        SearchCriteria<? extends Medication<?>> syrups = SearchCriteria.forCategory(Category.SYRUPS);
        syrups.addFor(VolumeMeasured.class, new VolumeParameter<Syrup>(Range.between(90, 110)));
        assertTrue(syrups.test(Medications.ambroxol()));
        assertTrue(syrups.supports(Medication.class));
    }

    @Test
    void runtimeTypedParameterIsRejectedWhenTheTargetDoesNotFit() {
        SearchCriteria<? extends Medication<?>> tablets = SearchCriteria.forCategory(Category.TABLETS);
        assertFalse(tablets.supports(VolumeMeasured.class));
        assertThrows(InvalidSearchArgumentException.class,
                () -> tablets.addFor(VolumeMeasured.class, new VolumeParameter<Syrup>(Range.atLeast(1))));
        assertThrows(InvalidSearchArgumentException.class,
                () -> tablets.addFor(Syrup.class, new FlavorParameter("cherry")));
    }

    @Test
    void parametersViewIsUnmodifiable() {
        SearchCriteria<Tablet> criteria = SearchCriteria.of(Tablet.class).add(new NameParameter("a"));
        assertThrows(UnsupportedOperationException.class, () -> criteria.parameters().clear());
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> SearchCriteria.of(null));
        assertThrows(NullPointerException.class, () -> SearchCriteria.of(Tablet.class).add(null));
    }

    @Test
    void criteriaWithEqualParametersAreEqual() {
        assertEquals(SearchCriteria.of(Tablet.class).add(new NameParameter("a")),
                SearchCriteria.of(Tablet.class).add(new NameParameter("a")));
    }
}
