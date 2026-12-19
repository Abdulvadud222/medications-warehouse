package com.epam.medwarehouse.entity.criteria;

import java.util.Objects;

/**
 * Inclusive range of comparable values. Either bound may be {@code null}, meaning the range is open
 * on that side: {@code Range.atMost(10)} contains every value not greater than 10.
 *
 * @param from lower bound, inclusive, or {@code null}
 * @param to   upper bound, inclusive, or {@code null}
 * @param <T>  type of the values
 */
public record Range<T extends Comparable<? super T>>(T from, T to) {

    public Range {
        if (from != null && to != null && from.compareTo(to) > 0) {
            throw new InvalidSearchArgumentException(
                    "range start " + from + " must not be greater than range end " + to);
        }
    }

    public static <T extends Comparable<? super T>> Range<T> between(T from, T to) {
        return new Range<>(Objects.requireNonNull(from, "from"), Objects.requireNonNull(to, "to"));
    }

    public static <T extends Comparable<? super T>> Range<T> atLeast(T from) {
        return new Range<>(Objects.requireNonNull(from, "from"), null);
    }

    public static <T extends Comparable<? super T>> Range<T> atMost(T to) {
        return new Range<>(null, Objects.requireNonNull(to, "to"));
    }

    public static <T extends Comparable<? super T>> Range<T> exactly(T value) {
        Objects.requireNonNull(value, "value");
        return new Range<>(value, value);
    }

    /** Checks whether the value lies within the range. */
    public boolean isIn(T value) {
        Objects.requireNonNull(value, "value");
        boolean within = from == null || from.compareTo(value) <= 0;
        return within && (to == null || value.compareTo(to) <= 0);
    }

    /** Throws if the lower bound is below the given minimum; used by parameters that forbid negatives. */
    Range<T> requireFromAtLeast(T minimum, String what) {
        if ((from != null && from.compareTo(minimum) < 0) || (to != null && to.compareTo(minimum) < 0)) {
            throw new InvalidSearchArgumentException(what + " can't be less than " + minimum + ", but range was " + this);
        }
        return this;
    }

    @Override
    public String toString() {
        return (from == null ? "" : from.toString()) + ";" + (to == null ? "" : to.toString());
    }
}
