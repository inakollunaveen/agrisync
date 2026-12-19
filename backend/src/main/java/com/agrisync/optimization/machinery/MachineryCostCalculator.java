package com.agrisync.optimization.machinery;

import com.agrisync.entity.Machinery;
import com.agrisync.enums.PricingUnit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class MachineryCostCalculator {

    public BigDecimal calculateWorkingHours(Machinery machinery, BigDecimal acreage) {
        return acreage.divide(machinery.getWorkingCapacityAcresPerHour(), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateRentalCost(Machinery machinery, BigDecimal acreage, BigDecimal hours) {
        BigDecimal base = machinery.getPricingUnit() == PricingUnit.PER_ACRE
                ? machinery.getPricePerUnit().multiply(acreage)
                : machinery.getPricePerUnit().multiply(hours);
        return base.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateSoloTotal(Machinery machinery, BigDecimal acreage) {
        BigDecimal hours = calculateWorkingHours(machinery, acreage);
        BigDecimal rental = calculateRentalCost(machinery, acreage, hours);
        return rental.add(machinery.getMobilizationCharge()).setScale(2, RoundingMode.HALF_UP);
    }
}
