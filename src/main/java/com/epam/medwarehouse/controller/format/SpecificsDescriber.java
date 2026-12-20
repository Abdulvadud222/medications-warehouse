package com.epam.medwarehouse.controller.format;

import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.MedicationVisitor;
import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;

/** One-line summary of the category specific fields, used in tables. */
final class SpecificsDescriber implements MedicationVisitor<String> {

    @Override
    public String visitTablet(Tablet tablet) {
        return tablet.getDosageMg() + " mg, " + tablet.getTabletsPerPack() + " tabs" + (tablet.isCoated() ? ", coated" : "");
    }

    @Override
    public String visitSyrup(Syrup syrup) {
        return syrup.getVolumeMl() + " ml, " + syrup.getConcentrationMgPerMl().stripTrailingZeros().toPlainString()
                + " mg/ml, " + syrup.getFlavor();
    }

    @Override
    public String visitInjection(Injection injection) {
        return injection.getVolumeMl() + " ml x " + injection.getAmpoulesPerPack() + " amp, " + injection.getRoute().code();
    }

    @Override
    public String visitOintment(Ointment ointment) {
        return ointment.getWeightG() + " g, " + ointment.getConcentrationPercent().stripTrailingZeros().toPlainString() + "%";
    }
}
