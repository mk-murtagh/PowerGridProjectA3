package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class PowerPlant {
    public static final int MAX_SUBSTATIONS = 20;
    public static final int MAX_SUBSTATION_DISTANCE = 100;

    @Id
    private int plantId;

    private int companyId;
    private int x;
    private int y;
    private double buildCost;
    private double maintenanceCost;
    private double powerProduced;

    public PowerPlant() {}

    public PowerPlant(int plantId, int companyId, int x, int y, double buildCost, double maintenanceCost) {
        this.plantId = plantId;
        this.companyId = companyId;
        this.x = x;
        this.y = y;
        this.buildCost = buildCost;
        this.maintenanceCost = maintenanceCost;
    }

    public void producePower(double amount) {
        this.powerProduced += amount;
    }

    public void stepDownPowerToSubstation(double powerToSend) {
        producePower(powerToSend);
    }

    public double recordGenerationCost() {
        return powerProduced * maintenanceCost;
    }

    public int getPlantId() {
        return plantId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double getBuildCost() {
        return buildCost;
    }

    public double getMaintenanceCost() {
        return maintenanceCost;
    }

    public double getPowerProduced() {
        return powerProduced;
    }
}
