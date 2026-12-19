package com.epam.medwarehouse.entity;

/**
 * Behaviour shared by liquid medications whose package is measured in millilitres
 * (syrups and injections). Lets the search treat these unrelated categories uniformly.
 */
public interface VolumeMeasured {

    /** Volume of one bottle or ampoule in millilitres. */
    int getVolumeMl();
}
