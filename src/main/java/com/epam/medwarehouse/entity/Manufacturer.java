package com.epam.medwarehouse.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Company that produces a medication. Extracted from {@link Medication} (Extract Class refactoring)
 * because the name and the country always travel together.
 */
public final class Manufacturer implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private String country;

    public Manufacturer() {
    }

    public Manufacturer(String name, String country) {
        setName(name);
        setCountry(country);
    }

    public String getName() {
        return name;
    }

    public Manufacturer setName(String name) {
        this.name = Validation.requireText(name, "manufacturer name");
        return this;
    }

    public String getCountry() {
        return country;
    }

    public Manufacturer setCountry(String country) {
        this.country = Validation.requireText(country, "manufacturer country");
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Manufacturer that)) {
            return false;
        }
        return Objects.equals(name, that.name) && Objects.equals(country, that.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, country);
    }

    @Override
    public String toString() {
        return name + " (" + country + ")";
    }
}
