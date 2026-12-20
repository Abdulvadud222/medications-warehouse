package com.epam.medwarehouse.controller.format;

import com.epam.medwarehouse.entity.Injection;
import com.epam.medwarehouse.entity.MedicationVisitor;
import com.epam.medwarehouse.entity.Ointment;
import com.epam.medwarehouse.entity.Syrup;
import com.epam.medwarehouse.entity.Tablet;

import java.util.LinkedHashMap;
import java.util.Map;

/** Labelled category specific fields for the detailed view of one medication. */
final class DetailLines implements MedicationVisitor<Map<String, String>> {

    @Override
    public Map<String, String> visitTablet(Tablet tablet) {
        Map<String, String> lines = new LinkedHashMap<>();
        lines.put("Dosage", tablet.getDosageMg() + " mg per tablet");
        lines.put("Tablets per pack", String.valueOf(tablet.getTabletsPerPack()));
        lines.put("Price per tablet", tablet.getPricePerTablet().toPlainString());
        lines.put("Coated", MedicationFormatter.yesNo(tablet.isCoated()));
        return lines;
    }

    @Override
    public Map<String, String> visitSyrup(Syrup syrup) {
        Map<String, String> lines = new LinkedHashMap<>();
        lines.put("Bottle volume", syrup.getVolumeMl() + " ml");
        lines.put("Concentration", syrup.getConcentrationMgPerMl().stripTrailingZeros().toPlainString() + " mg/ml");
        lines.put("Per bottle", syrup.getActiveIngredientPerBottleMg().stripTrailingZeros().toPlainString()
                + " mg of active ingredient");
        lines.put("Flavor", syrup.getFlavor());
        return lines;
    }

    @Override
    public Map<String, String> visitInjection(Injection injection) {
        Map<String, String> lines = new LinkedHashMap<>();
        lines.put("Ampoule volume", injection.getVolumeMl() + " ml");
        lines.put("Ampoules per pack", String.valueOf(injection.getAmpoulesPerPack()));
        lines.put("Price per ampoule", injection.getPricePerAmpoule().toPlainString());
        lines.put("Route", injection.getRoute().code() + " (" + injection.getRoute().description() + ")");
        return lines;
    }

    @Override
    public Map<String, String> visitOintment(Ointment ointment) {
        Map<String, String> lines = new LinkedHashMap<>();
        lines.put("Tube weight", ointment.getWeightG() + " g");
        lines.put("Concentration", ointment.getConcentrationPercent().stripTrailingZeros().toPlainString() + " %");
        return lines;
    }
}
