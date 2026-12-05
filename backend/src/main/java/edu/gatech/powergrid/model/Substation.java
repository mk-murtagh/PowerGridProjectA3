package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Substation {
    public static final int MAX_TRANSFORMERS = 10;
    public static final int MAX_TRANSFORMER_DISTANCE = 100;

    @Id
    private int substationId;

    private int plantId;
    private int x;
    private int y;
    private double buildCost;
    private double maintenanceCost;
    private double powerDistributed;

    public Substation() {}

    public Substation(int substationId, int plantId, int x, int y, double buildCost, double maintenanceCost) {
        this.substationId = substationId;
        this.plantId = plantId;
        this.x = x;
        this.y = y;
        this.buildCost = buildCost;
        this.maintenanceCost = maintenanceCost;
    }

    public boolean changeSource(int newPlantId) {
        this.plantId = newPlantId;
        return true;
    }

    public void stepDownPowerToTransformer(double powerToSend) {
        this.powerDistributed += powerToSend;
    }

    public double recordMaintenanceCost() {
        return maintenanceCost;
    }

    public int getSubstationId() {
        return substationId;
    }

    public int getPlantId() {
        return plantId;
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

    public double getPowerDistributed() {
        return powerDistributed;
    }
}
