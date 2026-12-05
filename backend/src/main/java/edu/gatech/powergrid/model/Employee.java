package edu.gatech.powergrid.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity 
public class Employee {
    @Id 
    private int employeeId;

    private String name;
    private String startDate;
    private double hourlyWage;
    
    public Employee() {}
    
    /* 
    private List<EquipmentIssues> equipmentIssues;

    
    public void dispatchTo(EquipmentIssues issue) {
        // logic to dispatch employee to equipment issue
    }*/

    public double calculateLaborCost(double hoursWorked) {
        return hoursWorked * this.hourlyWage;
    }
}
