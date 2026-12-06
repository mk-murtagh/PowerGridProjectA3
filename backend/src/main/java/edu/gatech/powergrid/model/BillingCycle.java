package edu.gatech.powergrid.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class BillingCycle {
    private final LocalDate startDate;
    private final LocalDate endDateExclusive;
    private final Map<Integer, Double> usageByAccount = new HashMap<>();

    private double totalCosts;
    private double revenue;

    public BillingCycle(LocalDate startDate, int billingCycleDays) {
        this.startDate = Objects.requireNonNull(startDate, "Start date is required.");
        if (billingCycleDays <= 0) {
            throw new IllegalArgumentException("Billing cycle must be at least one day.");
        }
        this.endDateExclusive = startDate.plusDays(billingCycleDays);
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDateExclusive() {
        return endDateExclusive;
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(startDate) && date.isBefore(endDateExclusive);
    }

    public void recordUsage(int accountNumber, double kWh) {
        usageByAccount.put(accountNumber, addAmount(getUsage(accountNumber), kWh));
    }

    public double getUsage(int accountNumber) {
        return usageByAccount.getOrDefault(accountNumber, 0.0);
    }

    public void recordCost(double amount) {
        totalCosts = addAmount(totalCosts, amount);
    }

    public double getTotalCosts() {
        return totalCosts;
    }

    public void recordPayment(double amount) {
        revenue = addAmount(revenue, amount);
    }

    public double getRevenue() {
        return revenue;
    }

    private static double addAmount(double currentTotal, double amount) {
        double newTotal = currentTotal + amount;
        if (amount < 0 || !Double.isFinite(newTotal)) {
            throw new IllegalArgumentException("Amount must be finite and nonnegative.");
        }
        return newTotal;
    }
}