package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity 
// possibly make this extend User in the future
public class Customer {
    
    @Id 
    private int accountNumber;

    private int transformerId;
    private String name;
    private String type;
    private int x;
    private int y;
    private Double customRate;
    private double powerUsage;
    private double amountDue;

    public Customer() {}
    
    public Customer(int accountNumber, int transformerId, String name, String type, int x, int y, Double customRate, double powerUsage, double amountDue) {
        this.accountNumber = accountNumber;
        this.transformerId = transformerId;
        this.name = name;
        this.type = type;
        this.x = x;
        this.y = y;
        this.customRate = customRate;
        this.powerUsage = powerUsage;
        this.amountDue = amountDue;
    }

    public void recordUsage(double usagekWh) {
        this.powerUsage += usagekWh;
    }

    public double calculateBill() {
        this.amountDue += this.powerUsage * this.customRate; 
        return this.amountDue;
    }

    public double getAmountDue() {
        return this.amountDue;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getTransformerId() {
        return transformerId;
    }

    public void requestPower(double kWh) {
        this.powerUsage += kWh;
    }

    public void updateCustomRate(Double newRate) {
        // should this be bool return? confirming param is within 
        this.customRate = newRate;
    }

    public boolean changeSource(int newTransformerId) {
        // change this to actual transformer object later
        this.transformerId = newTransformerId;
        return true; 
    }

    public void disconnectTransformer() {
        // -1 defined as disconnected from any transformer
        this.transformerId = -1;
    }
}
