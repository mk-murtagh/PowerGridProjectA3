package edu.gatech.powergrid.model;

import java.time.LocalDate;
import java.util.Objects;

public class BillingCycle {
    private final LocalDate startDate;
    private final LocalDate endDateExclusive;

    public BillingCycle(LocalDate startDate, int billingCycleDays) {
        this.startDate = Objects.requireNonNull(startDate, "Start date is required.");
        if (billingCycleDays <= 0) {
            throw new IllegalArgumentException("Billing cycle must be at least one day.");
        }
        endDateExclusive = startDate.plusDays(billingCycleDays);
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
}