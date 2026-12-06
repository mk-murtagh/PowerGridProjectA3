package edu.gatech.powergrid.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity 
public class Employee {
    @Id 
    private int employeeId;

    private int companyId;
    private String name;
    private String startDate;
    private double hourlyWage;
    
    public Employee() {}

    public Employee(int employeeId, int companyId, String name, String startDate, double hourlyWage) {
        this.employeeId = employeeId;
        this.companyId = companyId;
        this.name = name;
        this.startDate = startDate;
        this.hourlyWage = hourlyWage;
    }
    
    /* 
    private List<EquipmentIssues> equipmentIssues;

    
    public void dispatchTo(EquipmentIssues issue) {
        // logic to dispatch employee to equipment issue
    }*/

    public double calculateLaborCost(double hoursWorked) {
        return hoursWorked * this.hourlyWage;
    }

    public int getCompanyId() {
        return companyId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getStartDate() {
        return startDate;
    }

    public double getHourlyWage() {
        return hourlyWage;
    }
}
