package com.epam.medwarehouse.entity;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.StringJoiner;

/** Topical medication (ointment, cream or gel) sold in tubes. */
public class Ointment extends Medication<Ointment> {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final BigDecimal MAX_PERCENT = BigDecimal.valueOf(100);

    private int weightG;
    private BigDecimal concentrationPercent = BigDecimal.ZERO;

    public Ointment() {
    }

    @Override
    protected Ointment self() {
        return this;
    }

    @Override
    public Category getCategory() {
        return Category.OINTMENTS;
    }

    @Override
    public <R> R accept(MedicationVisitor<R> visitor) {
        return visitor.visitOintment(this);
    }

    /** Net weight of one tube in grams. */
    public int getWeightG() {
        return weightG;
    }

    public Ointment setWeightG(int weightG) {
        this.weightG = Validation.requirePositive(weightG, "weight");
        return this;
    }

    /** Share of the active ingredient in percent (0 < value <= 100). */
    public BigDecimal getConcentrationPercent() {
        return concentrationPercent;
    }

    public Ointment setConcentrationPercent(BigDecimal concentrationPercent) {
        Validation.requirePositive(concentrationPercent, "concentration");
        if (concentrationPercent.compareTo(MAX_PERCENT) > 0) {
            throw new IllegalArgumentException("concentration must not exceed 100%, but was " + concentrationPercent);
        }
        this.concentrationPercent = concentrationPercent;
        return this;
    }

    @Override
    protected void describeSpecificFields(StringJoiner joiner) {
        joiner.add("weightG=" + weightG).add("concentrationPercent=" + concentrationPercent);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Ointment ointment = (Ointment) o;
        return weightG == ointment.weightG && concentrationPercent.compareTo(ointment.concentrationPercent) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + 31 * weightG + concentrationPercent.stripTrailingZeros().hashCode();
    }
}
