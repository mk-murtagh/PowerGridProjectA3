package edu.gatech.powergrid.model;

import java.util.Objects;

public class EquipmentIssue {
    public enum EquipmentType {
        POWER_PLANT, SUBSTATION, TRANSFORMER
    }

    private final int issueId;
    private final EquipmentType equipmentType;
    private final int equipmentId;
    private final double hoursRequired;
    private final double materialCost;
    private Employee assignedEmployee;
    private boolean resolved;

    public EquipmentIssue(int issueId, EquipmentType equipmentType, int equipmentId,
                          double hoursRequired, double materialCost) {
        if (!Double.isFinite(hoursRequired) || hoursRequired < 0
                || !Double.isFinite(materialCost) || materialCost < 0) {
            throw new IllegalArgumentException(
                    "Repair hours and material cost must be finite and nonnegative.");
        }

        this.issueId = issueId;
        this.equipmentType = Objects.requireNonNull(equipmentType, "Equipment type is required.");
        this.equipmentId = equipmentId;
        this.hoursRequired = hoursRequired;
        this.materialCost = materialCost;
    }

    public int getIssueId() {
        return issueId;
    }

    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void assignEmployee(Employee employee) {
        assignedEmployee = employee;
    }

    public Employee getAssignedEmployee() {
        return assignedEmployee;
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