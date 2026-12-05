package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class PowerCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer companyId;

    private String longName;
    private String shortName;
    private double standardRate;
    private double totalCosts;
    private double revenue;

    public PowerCompany() {}

    public PowerCompany(String longName, String shortName, double standardRate) {
        this.longName = longName;
        this.shortName = shortName;
        this.standardRate = standardRate;
    }

    public void changeRate(double rate) {
        this.standardRate = rate;
    }

    public void recordCost(double amount) {
        this.totalCosts += amount;
    }

    public void recordRevenue(double amount) {
        this.revenue += amount;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public String getLongName() {
        return longName;
    }

    public String getShortName() {
        return shortName;
    }

    public double getStandardRate() {
        return standardRate;
    }

    public double getTotalCosts() {
        return totalCosts;
    }

    public double getRevenue() {
        return revenue;
    }
}
