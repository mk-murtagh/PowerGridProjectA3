package edu.gatech.powergrid.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.gatech.powergrid.model.ActivityLog;
import edu.gatech.powergrid.model.ActivityRecord;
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
import edu.gatech.powergrid.service.PowerCompanyService;
import edu.gatech.powergrid.service.PowerGridService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3001")
public class PowerGridController {
    private final PowerGridService grid;
    private final PowerCompanyService companyService;
    private final PowerCompanyRepository companies;
    private final CustomerRepository customers;

    private final PowerPlantRepository plants;
    private final SubstationRepository substations;
    private final TransformerRepository transformers;
    private final EmployeeRepository employees;
    private final EquipmentIssueRepository issues;
    private final ActivityLog activityLog;

    public PowerGridController(PowerGridService grid, PowerCompanyService companyService,
                               PowerCompanyRepository companies, CustomerRepository customers,
                               PowerPlantRepository plants, SubstationRepository substations,
                               TransformerRepository transformers, EmployeeRepository employees,
                               EquipmentIssueRepository issues, ActivityLog activityLog) {
        this.grid = grid;
        this.companyService = companyService;
        this.companies = companies;
        this.customers = customers;
        this.plants = plants;
        this.substations = substations;
        this.transformers = transformers;
        this.employees = employees;
        this.issues = issues;
        this.activityLog = activityLog;
    }

    @PostMapping("/companies")
    public ResponseEntity<?> createCompany(@RequestBody CompanyRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        PowerCompany company = grid.createCompany(req.longName(), req.shortName(), req.rate(), userId);
        if (company == null) {
            return fail("Short name is already taken.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(company);
    }

    @PostMapping("/companies/{companyId}/plants")
    public ResponseEntity<?> createPlant(@PathVariable int companyId, @RequestBody PlantRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.createPlant(companyId, req.plantId(), req.x(), req.y(),
                req.buildCost(), req.generationCostPerKWh(), userId), "Could not create plant.");
    }

    @PostMapping("/plants/{plantId}/substations")
    public ResponseEntity<?> createSubstation(@PathVariable int plantId, @RequestBody EquipmentRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.createSubstation(plantId, req.id(), req.x(), req.y(),
                req.buildCost(), req.maintenanceCost(), userId), "Could not create substation.");
    }

    @PostMapping("/substations/{substationId}/transformers")
    public ResponseEntity<?> createTransformer(@PathVariable int substationId, @RequestBody EquipmentRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.createTransformer(substationId, req.id(), req.x(), req.y(),
                req.buildCost(), req.maintenanceCost(), userId), "Could not create transformer.");
    }

    @PostMapping("/companies/{companyId}/customers")
    public ResponseEntity<?> addCustomer(@PathVariable int companyId, @RequestBody CustomerRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.addCustomer(companyId, req.accountNumber(), req.name(), req.type(),
                req.x(), req.y(), req.customRate(), userId), "Could not add customer.");
    }

    @PutMapping("/customers/{accountNumber}/transformer")
    public ResponseEntity<?> connectCustomer(@PathVariable int accountNumber, @RequestBody ConnectRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.addCustomerToTransformer(accountNumber, req.transformerId(), userId),
                "Could not connect customer to transformer.");
    }

    @PostMapping("/companies/{companyId}/employees")
    public ResponseEntity<?> hireEmployee(@PathVariable int companyId, @RequestBody EmployeeRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.hireEmployee(companyId, req.employeeId(), req.name(),
                req.startDate(), req.hourlyWage(), userId), "Could not hire employee.");
    }

    @PostMapping("/companies/{companyId}/issues")
    public ResponseEntity<?> createIssue(@PathVariable int companyId, @RequestBody IssueRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.createEquipmentIssue(companyId, req.issueId(), req.equipmentType(),
                req.equipmentId(), req.hoursRequired(), req.materialCost()), "Could not create equipment issue.");
    }

    @PostMapping("/issues/{issueId}/dispatch")
    public ResponseEntity<?> dispatchEmployee(@PathVariable int issueId, @RequestBody DispatchRequest req,
        @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.dispatchEmployee(issueId, req.employeeId()), "Could not dispatch employee.");
    }

    @PostMapping("/issues/{issueId}/resolve")
    public ResponseEntity<?> resolveIssue(@PathVariable int issueId, @RequestHeader(value = "X-User-Id", defaultValue = "0") int userId) {
        return result(companyService.resolveIssue(issueId), "Could not resolve issue.");
    }

    @PostMapping("/customers/{accountNumber}/power")
    public ResponseEntity<?> requestPower(@PathVariable int accountNumber, @RequestBody PowerRequest req) {
        return result(companyService.requestPower(accountNumber, req.kWh()), "Could not deliver power.");
    }

    @PostMapping("/companies/{companyId}/billing-cycle")
    public ResponseEntity<?> endBillingCycle(@PathVariable int companyId) {
        return result(companyService.chargeBillingCycle(companyId), "Company not found.");
    }

    @GetMapping("/companies/{companyId}")
    public ResponseEntity<PowerCompany> getCompany(@PathVariable int companyId) {
        return ResponseEntity.of(companies.findById(companyId));
    }

    @GetMapping("/companies/{companyId}/customers")
    public List<Customer> getCustomers(@PathVariable int companyId) {
        return customers.findByCompanyId(companyId);
    }

    @GetMapping("/companies")
    public List<PowerCompany> getCompanies() {
        List<PowerCompany> result = new ArrayList<>();
        companies.findAll().forEach(result::add);
        return result;
    }

    @GetMapping("/companies/{companyId}/overview")
    public ResponseEntity<CompanyOverview> getOverview(@PathVariable int companyId) {
        PowerCompany company = companies.findById(companyId).orElse(null);
        if (company == null) {
            return ResponseEntity.notFound().build();
        }

        List<PowerPlant> companyPlants = plants.findByCompanyId(companyId);
        List<Substation> companySubstations = new ArrayList<>();
        List<Transformer> companyTransformers = new ArrayList<>();

        for (PowerPlant plant : companyPlants) {
            List<Substation> plantSubstations =
                    substations.findByPlantId(plant.getPlantId());
            companySubstations.addAll(plantSubstations);

            for (Substation substation : plantSubstations) {
                companyTransformers.addAll(
                        transformers.findBySubstationId(substation.getSubstationId())
                );
            }
        }

        return ResponseEntity.ok(new CompanyOverview(
                company,
                companyPlants,
                companySubstations,
                companyTransformers,
                customers.findByCompanyId(companyId),
                employees.findByCompanyId(companyId),
                issues.findByCompanyId(companyId),
                activityLog.getActivityRecords(companyId)
        ));
    }

    public record CompanyOverview(
            PowerCompany company,
            List<PowerPlant> plants,
            List<Substation> substations,
            List<Transformer> transformers,
            List<Customer> customers,
            List<Employee> employees,
            List<EquipmentIssue> issues,
            List<ActivityRecord> activity
    ) {}

    private ResponseEntity<?> result(boolean ok, String message) {
        return ok ? ResponseEntity.ok().build() : fail(message);
    }

    private ResponseEntity<?> fail(String message) {
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    public record CompanyRequest(String longName, String shortName, double rate) {}
    public record PlantRequest(int plantId, int x, int y, double buildCost, double generationCostPerKWh) {}
    public record EquipmentRequest(int id, int x, int y, double buildCost, double maintenanceCost) {}
    public record CustomerRequest(int accountNumber, String name, String type, int x, int y, Double customRate) {}
    public record ConnectRequest(int transformerId) {}
    public record EmployeeRequest(int employeeId, String name, String startDate, double hourlyWage) {}
    public record IssueRequest(int issueId, EquipmentIssue.EquipmentType equipmentType, int equipmentId,
                               double hoursRequired, double materialCost) {}
    public record DispatchRequest(int employeeId) {}
    public record PowerRequest(double kWh) {}
}
