package com.epam.medwarehouse.entity;

/**
 * Visitor over the medication hierarchy. Upper layers use it to handle category specific data
 * (for example, to describe it) without {@code instanceof} chains.
 *
 * @param <R> result type
 */
public interface MedicationVisitor<R> {

    R visitTablet(Tablet tablet);

    R visitSyrup(Syrup syrup);

    R visitInjection(Injection injection);

    R visitOintment(Ointment ointment);
}
