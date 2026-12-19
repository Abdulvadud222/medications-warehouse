package com.epam.medwarehouse.entity;

import java.io.Serial;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.StringJoiner;

/** Solid oral medication sold in packs of tablets. */
public class Tablet extends Medication<Tablet> {

    @Serial
    private static final long serialVersionUID = 1L;

    private int dosageMg;
    private int tabletsPerPack;
    private boolean coated;

    public Tablet() {
    }

    @Override
    protected Tablet self() {
        return this;
    }

    @Override
    public Category getCategory() {
        return Category.TABLETS;
    }

    @Override
    public <R> R accept(MedicationVisitor<R> visitor) {
        return visitor.visitTablet(this);
    }

    /** Amount of active ingredient in one tablet, in milligrams. */
    public int getDosageMg() {
        return dosageMg;
    }

    public Tablet setDosageMg(int dosageMg) {
        this.dosageMg = Validation.requirePositive(dosageMg, "dosage");
        return this;
    }

    public int getTabletsPerPack() {
        return tabletsPerPack;
    }

    public Tablet setTabletsPerPack(int tabletsPerPack) {
        this.tabletsPerPack = Validation.requirePositive(tabletsPerPack, "tablets per pack");
        return this;
    }

    /** Whether the tablets have a film or enteric coating. */
    public boolean isCoated() {
        return coated;
    }

    public Tablet setCoated(boolean coated) {
        this.coated = coated;
        return this;
    }

    /** Price of a single tablet, or zero when the pack size is not set. */
    public BigDecimal getPricePerTablet() {
        if (tabletsPerPack == 0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE);
        }
        return getPrice().divide(BigDecimal.valueOf(tabletsPerPack), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    protected void describeSpecificFields(StringJoiner joiner) {
        joiner.add("dosageMg=" + dosageMg)
                .add("tabletsPerPack=" + tabletsPerPack)
                .add("coated=" + coated)
                .add("pricePerTablet=" + getPricePerTablet());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Tablet tablet = (Tablet) o;
        return dosageMg == tablet.dosageMg && tabletsPerPack == tablet.tabletsPerPack && coated == tablet.coated;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Objects.hash(dosageMg, tabletsPerPack, coated);
    }
}
