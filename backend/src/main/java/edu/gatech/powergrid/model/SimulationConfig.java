package edu.gatech.powergrid.model;

import java.time.LocalDate;
import java.util.List;

public record SimulationConfig(
        LocalDate startDate,
        int billingCycleDays,
        double defaultCompanyRate,
        List<EnergySource> energySources) {

    public SimulationConfig {
        if (startDate == null) {
            throw new IllegalArgumentException("Enter a simulation start date.");
        }
        if (billingCycleDays <= 0) {
            throw new IllegalArgumentException("Billing cycle must be at least one day.");
        }
        if (!Double.isFinite(defaultCompanyRate) || defaultCompanyRate < 0) {
            throw new IllegalArgumentException("Company rate must be finite and nonnegative.");
        }
        energySources = List.copyOf(energySources);
    }
}