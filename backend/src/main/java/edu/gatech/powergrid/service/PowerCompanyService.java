package edu.gatech.powergrid.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.gatech.powergrid.model.ActivityLog;
import edu.gatech.powergrid.model.Customer;
import edu.gatech.powergrid.model.Employee;
import edu.gatech.powergrid.model.EquipmentIssue;
import edu.gatech.powergrid.model.PowerCompany;
import edu.gatech.powergrid.model.PowerPlant;
import edu.gatech.powergrid.model.Substation;
import edu.gatech.powergrid.model.Transformer;
import edu.gatech.powergrid.repository.CustomerRepository;
import edu.gatech.powergrid.repository.EmployeeRepository;
import edu.gatech.powergrid.repository.EquipmentIssueRepository;
import edu.gatech.powergrid.repository.PowerCompanyRepository;
import edu.gatech.powergrid.repository.PowerPlantRepository;
import edu.gatech.powergrid.repository.SubstationRepository;
import edu.gatech.powergrid.repository.TransformerRepository;

@Service
public class PowerCompanyService {
    private final PowerCompanyRepository companies;
    private final PowerPlantRepository plants;
    private final SubstationRepository substations;
    private final TransformerRepository transformers;
    private final CustomerRepository customers;
    private final EmployeeRepository employees;
    private final EquipmentIssueRepository equipmentIssues;
    private final ActivityLog activityLog;

    public PowerCompanyService(PowerCompanyRepository companies,
                               PowerPlantRepository plants,
                               SubstationRepository substations,
                               TransformerRepository transformers,
                               CustomerRepository customers,
                               EmployeeRepository employees,
                               EquipmentIssueRepository equipmentIssues,
                               ActivityLog activityLog) {
        this.companies = companies;
        this.plants = plants;
        this.substations = substations;
        this.transformers = transformers;
        this.customers = customers;
        this.employees = employees;
        this.equipmentIssues = equipmentIssues;
        this.activityLog = activityLog;
    }

    // create structure of company (plants, substations, transformers)

    @Transactional
    public boolean createPlant(int companyId, int plantId, int x, int y, double buildCost, double generationCostPerKWh, int userId) {
        if (!companies.existsById(companyId) || plants.existsById(plantId)) {
            return false;
        }
        plants.save(new PowerPlant(plantId, companyId, x, y, buildCost, generationCostPerKWh));
        addCostToCompany(companyId, buildCost);
        activityLog.logActivity(companyId, userId, "Created plant " + plantId);
        return true;
    }

    @Transactional
    public boolean createSubstation(int plantId, int substationId, int x, int y, double buildCost, double maintenanceCost, int userId) {
        PowerPlant plant = plants.findById(plantId).orElse(null);
        if (plant == null || substations.existsById(substationId) || !plantHasRoom(plantId)
                || Transformer.calculateDistance(plant.getX(), plant.getY(), x, y) > PowerPlant.MAX_SUBSTATION_DISTANCE) {
            return false;
        }
        substations.save(new Substation(substationId, plantId, x, y, buildCost, maintenanceCost));
        addCostToCompany(plant.getCompanyId(), buildCost);
        activityLog.logActivity(plant.getCompanyId(), userId, "Created substation " + substationId);
        return true;
    }

    @Transactional
    public boolean createTransformer(int substationId, int transformerId, int x, int y, double installCost, double maintenanceCost, int userId) {
        Substation substation = substations.findById(substationId).orElse(null);
        if (substation == null || transformerId <= 0 || transformers.existsById(transformerId) || !substationHasRoom(substationId)
                || Transformer.calculateDistance(substation.getX(), substation.getY(), x, y) > Substation.MAX_TRANSFORMER_DISTANCE) {
            return false;
        }
        transformers.save(new Transformer(transformerId, substationId, x, y, installCost, maintenanceCost));
        PowerPlant plant = plants.findById(substation.getPlantId()).orElseThrow();
        addCostToCompany(plant.getCompanyId(), installCost);
        activityLog.logActivity(plant.getCompanyId(), userId, "Created transformer " + transformerId);
        return true;
    }

    @Transactional
    public boolean changeSubstationSource(int substationId, int newPlantId, int userId) {
        Substation substation = substations.findById(substationId).orElse(null);
        PowerPlant plant = plants.findById(newPlantId).orElse(null);
        if (substation == null || plant == null || !plantHasRoom(newPlantId)
                || Transformer.calculateDistance(plant.getX(), plant.getY(), substation.getX(), substation.getY()) > PowerPlant.MAX_SUBSTATION_DISTANCE) {
            return false;
        }
        substation.changeSource(newPlantId);
        substations.save(substation);
        activityLog.logActivity(plant.getCompanyId(), userId, "Changed substation source " + substationId);
        return true;
    }

    @Transactional
    public boolean changeTransformerSource(int transformerId, int newSubstationId, int userId) {
        Transformer transformer = transformers.findById(transformerId).orElse(null);
        Substation substation = substations.findById(newSubstationId).orElse(null);
        if (transformer == null || substation == null || !substationHasRoom(newSubstationId)
                || Transformer.calculateDistance(substation.getX(), substation.getY(), transformer.getX(), transformer.getY()) > Substation.MAX_TRANSFORMER_DISTANCE) {
            return false;
        }
        transformer.changeSource(newSubstationId);
        transformers.save(transformer);
        activityLog.logActivity(substation.getPlantId(), userId, "Changed transformer source " + transformerId);
        return true;
    }

    @Transactional
    public boolean addCustomer(int companyId, int accountNumber, String name, String type, int x, int y, Double customRate, int userId) {
        if (!companies.existsById(companyId) || customers.existsById(accountNumber)) {
            return false;
        }
        customers.save(new Customer(accountNumber, companyId, -1, name, type, x, y, customRate, 0, 0));
        activityLog.logActivity(companyId, userId, "Added customer " + accountNumber);
        return true;
    }

    @Transactional
    public boolean hireEmployee(int companyId, int employeeId, String name, String startDate, double hourlyWage, int userId) {
        if (!companies.existsById(companyId) || employees.existsById(employeeId)) {
            return false;
        }
        employees.save(new Employee(employeeId, companyId, name, startDate, hourlyWage));
        activityLog.logActivity(companyId, userId, "Hired employee " + employeeId);
        return true;
    }

    @Transactional
    public boolean addCustomerToTransformer(int accountNumber, int transformerId, int userId) {
        Customer customer = customers.findById(accountNumber).orElse(null);
        Transformer transformer = transformers.findById(transformerId).orElse(null);
        if (customer == null || transformer == null || !transformerHasRoom(transformerId)
                || Transformer.calculateDistance(transformer.getX(), transformer.getY(), customer.getX(), customer.getY()) > Transformer.MAX_CUSTOMER_DISTANCE
                || companyOfTransformer(transformer) != customer.getCompanyId()) {
            return false;
        }
        customer.changeSource(transformerId);
        customers.save(customer);
        activityLog.logActivity(customer.getCompanyId(), userId, "Added customer " + accountNumber + " to transformer " + transformerId);
        return true;
    }

    @Transactional
    public boolean removePlant(int plantId, int userId) {
        if (!plants.existsById(plantId) || substations.countByPlantId(plantId) > 0) {
            return false;
        }
        plants.deleteById(plantId);
        //activityLog.logActivity(plant.getCompanyId(), userId, "Removed plant " + plantId);
        return true;
    }

    @Transactional
    public boolean removeSubstation(int substationId, int userId) {
        if (!substations.existsById(substationId) || transformers.countBySubstationId(substationId) > 0) {
            return false;
        }
        substations.deleteById(substationId);
        //activityLog.logActivity(substation.getCompanyId(), userId, "Removed substation " + substationId);
        return true;
    }

    @Transactional
    public boolean removeTransformer(int transformerId, int userId) {
        if (!transformers.existsById(transformerId) || customers.countByTransformerId(transformerId) > 0) {
            return false;
        }
        transformers.deleteById(transformerId);
        //activityLog.logActivity(transformer.getCompanyId(), userId, "Removed transformer " + transformerId);
        return true;
    }

    @Transactional
    public boolean removeCustomerFromTransformer(int accountNumber, int userId) {
        Customer customer = customers.findById(accountNumber).orElse(null);
        if (customer == null) {
            return false;
        }
        customer.disconnectTransformer();
        customers.save(customer);
        //activityLog.logActivity(customer.getCompanyId(), userId, "Removed customer " + accountNumber + " from transformer " + customer.getTransformerId());
        return true;
    }

    @Transactional
    public boolean requestPower(int accountNumber, double kWh) {
        Customer customer = customers.findById(accountNumber).orElse(null);
        if (customer == null || kWh <= 0) {
            return false;
        }
        Transformer transformer = transformers.findById(customer.getTransformerId()).orElse(null);
        if (transformer == null) {
            return false;
        }
        Substation substation = substations.findById(transformer.getSubstationId()).orElseThrow();
        PowerPlant plant = plants.findById(substation.getPlantId()).orElseThrow();

        plant.stepDownPowerToSubstation(kWh);
        substation.stepDownPowerToTransformer(kWh);
        transformer.stepDownPowerToCustomer(kWh);
        customer.recordUsage(kWh);

        plants.save(plant);
        substations.save(substation);
        transformers.save(transformer);
        customers.save(customer);
        return true;
    }

    @Transactional
    public boolean createEquipmentIssue(int companyId, int issueId, EquipmentIssue.EquipmentType equipmentType,
                                        int equipmentId, double hoursRequired, double materialCost) {
        if (!companies.existsById(companyId) || equipmentIssues.existsById(issueId)) {
            return false;
        }
        equipmentIssues.save(new EquipmentIssue(issueId, companyId, equipmentType, equipmentId, hoursRequired, materialCost));
        return true;
    }

    @Transactional
    public boolean dispatchEmployee(int issueId, int employeeId) {
        EquipmentIssue issue = equipmentIssues.findById(issueId).orElse(null);
        Employee employee = employees.findById(employeeId).orElse(null);
        if (issue == null || employee == null || issue.isResolved()
                || employee.getCompanyId() != issue.getCompanyId()) {
            return false;
        }
        issue.assignEmployee(employeeId);
        equipmentIssues.save(issue);
        return true;
    }

    @Transactional
    public boolean resolveIssue(int issueId) {
        EquipmentIssue issue = equipmentIssues.findById(issueId).orElse(null);
        if (issue == null || issue.isResolved()) {
            return false;
        }
        Employee employee = employees.findById(issue.getEmployeeId()).orElse(null);
        if (employee == null) {
            return false;
        }
        addCostToCompany(issue.getCompanyId(), issue.recordRepairCost(employee));
        issue.resolveIssue();
        equipmentIssues.save(issue);
        return true;
    }

    @Transactional
    public boolean chargeBillingCycle(int companyId) {
        PowerCompany company = companies.findById(companyId).orElse(null);
        if (company == null) {
            return false;
        }
        double total = 0;
        for (PowerPlant plant : plants.findByCompanyId(companyId)) {
            total += plant.chargeGenerationCost();
            plants.save(plant);
            for (Substation substation : substations.findByPlantId(plant.getPlantId())) {
                total += substation.recordMaintenanceCost();
                for (Transformer transformer : transformers.findBySubstationId(substation.getSubstationId())) {
                    total += transformer.recordMaintenanceCost();
                }
            }
        }
        company.recordCost(total);

        double revenue = 0;
        for (Customer customer : customers.findByCompanyId(companyId)) {
            revenue += customer.calculateBill(company.getStandardRate());
            customers.save(customer);
        }
        company.recordRevenue(revenue);
        companies.save(company);
        return true;
    }

    private boolean plantHasRoom(int plantId) {
        return substations.countByPlantId(plantId) < PowerPlant.MAX_SUBSTATIONS;
    }

    private boolean substationHasRoom(int substationId) {
        return transformers.countBySubstationId(substationId) < Substation.MAX_TRANSFORMERS;
    }

    private boolean transformerHasRoom(int transformerId) {
        return customers.countByTransformerId(transformerId) < Transformer.MAX_CUSTOMERS;
    }

    private void addCostToCompany(int companyId, double amount) {
        PowerCompany company = companies.findById(companyId).orElseThrow();
        company.recordCost(amount);
        companies.save(company);
    }

    private int companyOfTransformer(Transformer transformer) {
        Substation substation = substations.findById(transformer.getSubstationId()).orElseThrow();
        return plants.findById(substation.getPlantId()).orElseThrow().getCompanyId();
    }
}
