package com.epam.medwarehouse.entity;

import java.io.Serial;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.StringJoiner;

/** Medication for parenteral use, sold in packs of ampoules. */
public class Injection extends Medication<Injection> implements VolumeMeasured {

    @Serial
    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private int ampoulesPerPack;
    private AdministrationRoute route = AdministrationRoute.INTRAMUSCULAR;

    public Injection() {
    }

    @Override
    protected Injection self() {
        return this;
    }

    @Override
    public Category getCategory() {
        return Category.INJECTIONS;
    }

    @Override
    public <R> R accept(MedicationVisitor<R> visitor) {
        return visitor.visitInjection(this);
    }

    /** Volume of one ampoule in millilitres. */
    @Override
    public int getVolumeMl() {
        return volumeMl;
    }

    public Injection setVolumeMl(int volumeMl) {
        this.volumeMl = Validation.requirePositive(volumeMl, "volume");
        return this;
    }

    public int getAmpoulesPerPack() {
        return ampoulesPerPack;
    }

    public Injection setAmpoulesPerPack(int ampoulesPerPack) {
        this.ampoulesPerPack = Validation.requirePositive(ampoulesPerPack, "ampoules per pack");
        return this;
    }

    public AdministrationRoute getRoute() {
        return route;
    }

    public Injection setRoute(AdministrationRoute route) {
        this.route = Objects.requireNonNull(route, "route must not be null");
        return this;
    }

    /** Price of a single ampoule, or zero when the pack size is not set. */
    public BigDecimal getPricePerAmpoule() {
        if (ampoulesPerPack == 0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE);
        }
        return getPrice().divide(BigDecimal.valueOf(ampoulesPerPack), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    protected void describeSpecificFields(StringJoiner joiner) {
        joiner.add("volumeMl=" + volumeMl)
                .add("ampoulesPerPack=" + ampoulesPerPack)
                .add("route=" + route)
                .add("pricePerAmpoule=" + getPricePerAmpoule());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Injection injection = (Injection) o;
        return volumeMl == injection.volumeMl && ampoulesPerPack == injection.ampoulesPerPack
                && route == injection.route;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Objects.hash(volumeMl, ampoulesPerPack, route);
    }
}
