package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Transformer {
    public static final int MAX_CUSTOMERS = 5;
    public static final int MAX_CUSTOMER_DISTANCE = 100;

    @Id
    private int transformerId;

    private int substationId;
    private int x;
    private int y;
    private double installCost;
    private double maintenanceCost;
    private double powerDistributed;

    public Transformer() {}

    public Transformer(int transformerId, int substationId, int x, int y, double installCost, double maintenanceCost) {
        this.transformerId = transformerId;
        this.substationId = substationId;
        this.x = x;
        this.y = y;
        this.installCost = installCost;
        this.maintenanceCost = maintenanceCost;
    }

    public boolean changeSource(int newSubstationId) {
        this.substationId = newSubstationId;
        return true;
    }

    public void stepDownPowerToCustomer(double powerToSend) {
        this.powerDistributed += powerToSend;
    }

    public static int calculateDistance(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public double recordMaintenanceCost() {
        return maintenanceCost;
    }

    public int getTransformerId() {
        return transformerId;
    }

    public int getSubstationId() {
        return substationId;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double getInstallCost() {
        return installCost;
    }

    public double getMaintenanceCost() {
        return maintenanceCost;
    }

    public double getPowerDistributed() {
        return powerDistributed;
    }
}
