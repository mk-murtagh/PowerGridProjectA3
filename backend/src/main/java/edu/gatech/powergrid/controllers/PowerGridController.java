package edu.gatech.powergrid.controllers;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.gatech.powergrid.model.Customer;
import edu.gatech.powergrid.model.EquipmentIssue;
import edu.gatech.powergrid.model.PowerCompany;
import edu.gatech.powergrid.repository.CustomerRepository;
import edu.gatech.powergrid.repository.PowerCompanyRepository;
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

    public PowerGridController(PowerGridService grid, PowerCompanyService companyService,
                               PowerCompanyRepository companies, CustomerRepository customers) {
        this.grid = grid;
        this.companyService = companyService;
        this.companies = companies;
        this.customers = customers;
    }

    @PostMapping("/companies")
    public ResponseEntity<?> createCompany(@RequestBody CompanyRequest req) {
        PowerCompany company = grid.createCompany(req.longName(), req.shortName(), req.rate());
        if (company == null) {
            return fail("Short name is already taken.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(company);
    }

    @PostMapping("/companies/{companyId}/plants")
    public ResponseEntity<?> createPlant(@PathVariable int companyId, @RequestBody PlantRequest req) {
        return result(companyService.createPlant(companyId, req.plantId(), req.x(), req.y(),
                req.buildCost(), req.generationCostPerKWh()), "Could not create plant.");
    }

    @PostMapping("/plants/{plantId}/substations")
    public ResponseEntity<?> createSubstation(@PathVariable int plantId, @RequestBody EquipmentRequest req) {
        return result(companyService.createSubstation(plantId, req.id(), req.x(), req.y(),
                req.buildCost(), req.maintenanceCost()), "Could not create substation.");
    }

    @PostMapping("/substations/{substationId}/transformers")
    public ResponseEntity<?> createTransformer(@PathVariable int substationId, @RequestBody EquipmentRequest req) {
        return result(companyService.createTransformer(substationId, req.id(), req.x(), req.y(),
                req.buildCost(), req.maintenanceCost()), "Could not create transformer.");
    }

    @PostMapping("/companies/{companyId}/customers")
    public ResponseEntity<?> addCustomer(@PathVariable int companyId, @RequestBody CustomerRequest req) {
        return result(companyService.addCustomer(companyId, req.accountNumber(), req.name(), req.type(),
                req.x(), req.y(), req.customRate()), "Could not add customer.");
    }

    @PutMapping("/customers/{accountNumber}/transformer")
    public ResponseEntity<?> connectCustomer(@PathVariable int accountNumber, @RequestBody ConnectRequest req) {
        return result(companyService.addCustomerToTransformer(accountNumber, req.transformerId()),
                "Could not connect customer to transformer.");
    }

    @PostMapping("/companies/{companyId}/employees")
    public ResponseEntity<?> hireEmployee(@PathVariable int companyId, @RequestBody EmployeeRequest req) {
        return result(companyService.hireEmployee(companyId, req.employeeId(), req.name(),
                req.startDate(), req.hourlyWage()), "Could not hire employee.");
    }

    @PostMapping("/companies/{companyId}/issues")
    public ResponseEntity<?> createIssue(@PathVariable int companyId, @RequestBody IssueRequest req) {
        return result(companyService.createEquipmentIssue(companyId, req.issueId(), req.equipmentType(),
                req.equipmentId(), req.hoursRequired(), req.materialCost()), "Could not create equipment issue.");
    }

    @PostMapping("/issues/{issueId}/dispatch")
    public ResponseEntity<?> dispatchEmployee(@PathVariable int issueId, @RequestBody DispatchRequest req) {
        return result(companyService.dispatchEmployee(issueId, req.employeeId()), "Could not dispatch employee.");
    }

    @PostMapping("/issues/{issueId}/resolve")
    public ResponseEntity<?> resolveIssue(@PathVariable int issueId) {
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
