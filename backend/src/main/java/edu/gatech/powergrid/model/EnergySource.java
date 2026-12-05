package edu.gatech.powergrid.model;

public record EnergySource(String name, double maxOutputKWh, double costPerKWh,
                           double minDistance, double maxDistance) {

    public EnergySource {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enter an energy source name.");
        }
        if (!nonnegative(maxOutputKWh) || !nonnegative(costPerKWh)
                || !nonnegative(minDistance) || !nonnegative(maxDistance)
                || minDistance > maxDistance) {
            throw new IllegalArgumentException("Invalid output, cost, or distance range.");
        }
    }

    public boolean allowsDistance(double distance) {
        return distance >= minDistance && distance <= maxDistance;
    }

    public double calculateGenerationCost(double amountKWh) {
        if (!nonnegative(amountKWh) || amountKWh > maxOutputKWh) {
            throw new IllegalArgumentException("Requested energy is outside the allowed range.");
        }
        return amountKWh * costPerKWh;
    }

    private static boolean nonnegative(double value) {
        return Double.isFinite(value) && value >= 0;
    }
}