package com.epam.medwarehouse.entity;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.StringJoiner;

/** Liquid oral medication sold in bottles. */
public class Syrup extends Medication<Syrup> implements VolumeMeasured {

    @Serial
    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private BigDecimal concentrationMgPerMl = BigDecimal.ZERO;
    private String flavor;

    public Syrup() {
    }

    @Override
    protected Syrup self() {
        return this;
    }

    @Override
    public Category getCategory() {
        return Category.SYRUPS;
    }

    @Override
    public <R> R accept(MedicationVisitor<R> visitor) {
        return visitor.visitSyrup(this);
    }

    /** Volume of one bottle in millilitres. */
    @Override
    public int getVolumeMl() {
        return volumeMl;
    }

    public Syrup setVolumeMl(int volumeMl) {
        this.volumeMl = Validation.requirePositive(volumeMl, "volume");
        return this;
    }

    /** Milligrams of active ingredient in one millilitre. */
    public BigDecimal getConcentrationMgPerMl() {
        return concentrationMgPerMl;
    }

    public Syrup setConcentrationMgPerMl(BigDecimal concentrationMgPerMl) {
        this.concentrationMgPerMl = Validation.requirePositive(concentrationMgPerMl, "concentration");
        return this;
    }

    public String getFlavor() {
        return flavor;
    }

    public Syrup setFlavor(String flavor) {
        this.flavor = Validation.requireText(flavor, "flavor");
        return this;
    }

    /** Total amount of active ingredient in one bottle, in milligrams. */
    public BigDecimal getActiveIngredientPerBottleMg() {
        return concentrationMgPerMl.multiply(BigDecimal.valueOf(volumeMl));
    }

    @Override
    protected void describeSpecificFields(StringJoiner joiner) {
        joiner.add("volumeMl=" + volumeMl)
                .add("concentrationMgPerMl=" + concentrationMgPerMl)
                .add("flavor=" + flavor)
                .add("activeIngredientPerBottleMg=" + getActiveIngredientPerBottleMg());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Syrup syrup = (Syrup) o;
        return volumeMl == syrup.volumeMl
                && concentrationMgPerMl.compareTo(syrup.concentrationMgPerMl) == 0
                && Objects.equals(flavor, syrup.flavor);
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Objects.hash(volumeMl, concentrationMgPerMl.stripTrailingZeros(), flavor);
    }
}
