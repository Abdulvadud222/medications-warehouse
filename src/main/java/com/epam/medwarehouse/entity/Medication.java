package com.epam.medwarehouse.entity;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * Base class of every product kept in the medications warehouse.
 *
 * <p>The class follows the JavaBeans conventions (private fields, accessors, a public
 * parameterless constructor in every concrete subclass, {@link Serializable}) while its setters
 * return {@code SELF}, so objects can be built fluently:
 * {@code new Tablet().setId("TAB-001").setName("Paracetamol").setDosageMg(500)}.
 * The self type parameter lets setters declared here return the concrete subclass.</p>
 *
 * @param <SELF> the concrete subclass
 */
public abstract class Medication<SELF extends Medication<SELF>> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Money values are kept with two digits after the point. */
    public static final int MONEY_SCALE = 2;

    private String id;
    private String name;
    private String activeIngredient;
    private Manufacturer manufacturer;
    private BigDecimal price = BigDecimal.ZERO.setScale(MONEY_SCALE);
    private int quantity;
    private LocalDate expiryDate;
    private boolean prescriptionRequired;
    private StorageCondition storageCondition = StorageCondition.ROOM;

    protected Medication() {
    }

    /** Returns {@code this} typed as the concrete subclass; used to keep setters fluent. */
    protected abstract SELF self();

    /** Category the medication belongs to. */
    public abstract Category getCategory();

    /** Dispatches to the visitor method for the concrete type. */
    public abstract <R> R accept(MedicationVisitor<R> visitor);

    public final String getId() {
        return id;
    }

    public final SELF setId(String id) {
        this.id = Validation.requireText(id, "id");
        return self();
    }

    public final String getName() {
        return name;
    }

    public final SELF setName(String name) {
        this.name = Validation.requireText(name, "name");
        return self();
    }

    public final String getActiveIngredient() {
        return activeIngredient;
    }

    public final SELF setActiveIngredient(String activeIngredient) {
        this.activeIngredient = Validation.requireText(activeIngredient, "active ingredient");
        return self();
    }

    public final Manufacturer getManufacturer() {
        return manufacturer;
    }

    public final SELF setManufacturer(Manufacturer manufacturer) {
        this.manufacturer = Objects.requireNonNull(manufacturer, "manufacturer must not be null");
        return self();
    }

    /** Price of one package. */
    public final BigDecimal getPrice() {
        return price;
    }

    public final SELF setPrice(BigDecimal price) {
        this.price = Validation.requireNonNegative(price, "price").setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        return self();
    }

    /** Number of packages in stock. */
    public final int getQuantity() {
        return quantity;
    }

    public final SELF setQuantity(int quantity) {
        this.quantity = Validation.requireNonNegative(quantity, "quantity");
        return self();
    }

    /** Last day the medication may be used. */
    public final LocalDate getExpiryDate() {
        return expiryDate;
    }

    public final SELF setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = Objects.requireNonNull(expiryDate, "expiry date must not be null");
        return self();
    }

    public final boolean isPrescriptionRequired() {
        return prescriptionRequired;
    }

    public final SELF setPrescriptionRequired(boolean prescriptionRequired) {
        this.prescriptionRequired = prescriptionRequired;
        return self();
    }

    public final StorageCondition getStorageCondition() {
        return storageCondition;
    }

    public final SELF setStorageCondition(StorageCondition storageCondition) {
        this.storageCondition = Objects.requireNonNull(storageCondition, "storage condition must not be null");
        return self();
    }

    /** Value of the whole stock of this item: price multiplied by quantity. */
    public final BigDecimal getTotalCost() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Price of one unit when a package holds {@code units} of them (tablets, ampoules...), or zero
     * when the package size is not known yet.
     */
    protected final BigDecimal pricePerUnit(int units) {
        if (units <= 0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE);
        }
        return price.divide(BigDecimal.valueOf(units), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /** A medication is expired on the day after its expiry date. */
    public final boolean isExpiredOn(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        return expiryDate != null && expiryDate.isBefore(date);
    }

    /** Days left until the expiry date; negative when the medication is already expired. */
    public final long daysUntilExpiry(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(expiryDate, "expiry date is not set");
        return ChronoUnit.DAYS.between(date, expiryDate);
    }

    /** Lets subclasses add their own fields to {@link #toString()}. */
    protected void describeSpecificFields(StringJoiner joiner) {
        // no specific fields by default
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Medication<?> that = (Medication<?>) o;
        return quantity == that.quantity
                && prescriptionRequired == that.prescriptionRequired
                && Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(activeIngredient, that.activeIngredient)
                && Objects.equals(manufacturer, that.manufacturer)
                && Objects.equals(price, that.price)
                && Objects.equals(expiryDate, that.expiryDate)
                && storageCondition == that.storageCondition;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, activeIngredient, manufacturer, price, quantity, expiryDate,
                prescriptionRequired, storageCondition);
    }

    @Override
    public String toString() {
        StringJoiner joiner = new StringJoiner(", ", getClass().getSimpleName() + "{", "}")
                .add("id=" + id)
                .add("name=" + name)
                .add("activeIngredient=" + activeIngredient)
                .add("manufacturer=" + manufacturer)
                .add("price=" + price)
                .add("quantity=" + quantity)
                .add("totalCost=" + getTotalCost())
                .add("expiryDate=" + expiryDate)
                .add("prescriptionRequired=" + prescriptionRequired)
                .add("storageCondition=" + storageCondition);
        describeSpecificFields(joiner);
        return joiner.toString();
    }
}
