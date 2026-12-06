package edu.gatech.powergrid.model;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class EquipmentIssue {
    public enum EquipmentType {
        POWER_PLANT, SUBSTATION, TRANSFORMER
    }

    @Id
    private int issueId;

    private int companyId;
    @Enumerated(EnumType.STRING)
    private EquipmentType equipmentType;
    private int equipmentId;
    private double hoursRequired;
    private double materialCost;
    private int employeeId = -1;
    private boolean resolved;

    public EquipmentIssue() {}

    public EquipmentIssue(int issueId, int companyId, EquipmentType equipmentType, int equipmentId,
                          double hoursRequired, double materialCost) {
        if (!Double.isFinite(hoursRequired) || hoursRequired < 0
                || !Double.isFinite(materialCost) || materialCost < 0) {
            throw new IllegalArgumentException(
                    "Repair hours and material cost must be finite and nonnegative.");
        }

        this.issueId = issueId;
        this.companyId = companyId;
        this.equipmentType = Objects.requireNonNull(equipmentType, "Equipment type is required.");
        this.equipmentId = equipmentId;
        this.hoursRequired = hoursRequired;
        this.materialCost = materialCost;
    }

    public int getIssueId() {
        return issueId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void assignEmployee(int employeeId) {
        this.employeeId = employeeId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public double getHoursRequired() {
        return hoursRequired;
    }

    public double getMaterialCost() {
        return materialCost;
    }

    public double recordRepairCost(Employee employee) {
        return materialCost + employee.calculateLaborCost(hoursRequired);
    }

    public void resolveIssue() {
        resolved = true;
    }

    public boolean isResolved() {
        return resolved;
    }
}