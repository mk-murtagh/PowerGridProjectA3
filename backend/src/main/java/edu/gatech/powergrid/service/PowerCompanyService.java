package edu.gatech.powergrid.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.gatech.powergrid.model.Customer;
import edu.gatech.powergrid.model.PowerCompany;
import edu.gatech.powergrid.model.PowerPlant;
import edu.gatech.powergrid.model.Substation;
import edu.gatech.powergrid.model.Transformer;
import edu.gatech.powergrid.repository.CustomerRepository;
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

    public PowerCompanyService(PowerCompanyRepository companies,
                               PowerPlantRepository plants,
                               SubstationRepository substations,
                               TransformerRepository transformers,
                               CustomerRepository customers) {
        this.companies = companies;
        this.plants = plants;
        this.substations = substations;
        this.transformers = transformers;
        this.customers = customers;
    }

    // create structure of company (plants, substations, transformers)

    @Transactional
    public boolean createPlant(int companyId, int plantId, int x, int y, double buildCost, double maintenanceCost) {
        if (!companies.existsById(companyId) || plants.existsById(plantId)) {
            return false;
        }
        plants.save(new PowerPlant(plantId, companyId, x, y, buildCost, maintenanceCost));
        addCostToCompany(companyId, buildCost);
        return true;
    }

    @Transactional
    public boolean createSubstation(int plantId, int substationId, int x, int y, double buildCost, double maintenanceCost) {
        PowerPlant plant = plants.findById(plantId).orElse(null);
        if (plant == null || substations.existsById(substationId) || !plantHasRoom(plantId)
                || Transformer.calculateDistance(plant.getX(), plant.getY(), x, y) > PowerPlant.MAX_SUBSTATION_DISTANCE) {
            return false;
        }
        substations.save(new Substation(substationId, plantId, x, y, buildCost, maintenanceCost));
        addCostToCompany(plant.getCompanyId(), buildCost);
        return true;
    }

    @Transactional
    public boolean createTransformer(int substationId, int transformerId, int x, int y, double installCost, double maintenanceCost) {
        Substation substation = substations.findById(substationId).orElse(null);
        if (substation == null || transformerId <= 0 || transformers.existsById(transformerId) || !substationHasRoom(substationId)
                || Transformer.calculateDistance(substation.getX(), substation.getY(), x, y) > Substation.MAX_TRANSFORMER_DISTANCE) {
            return false;
        }
        transformers.save(new Transformer(transformerId, substationId, x, y, installCost, maintenanceCost));
        PowerPlant plant = plants.findById(substation.getPlantId()).orElseThrow();
        addCostToCompany(plant.getCompanyId(), installCost);
        return true;
    }

    @Transactional
    public boolean changeSubstationSource(int substationId, int newPlantId) {
        Substation substation = substations.findById(substationId).orElse(null);
        PowerPlant plant = plants.findById(newPlantId).orElse(null);
        if (substation == null || plant == null || !plantHasRoom(newPlantId)
                || Transformer.calculateDistance(plant.getX(), plant.getY(), substation.getX(), substation.getY()) > PowerPlant.MAX_SUBSTATION_DISTANCE) {
            return false;
        }
        substation.changeSource(newPlantId);
        substations.save(substation);
        return true;
    }

    @Transactional
    public boolean changeTransformerSource(int transformerId, int newSubstationId) {
        Transformer transformer = transformers.findById(transformerId).orElse(null);
        Substation substation = substations.findById(newSubstationId).orElse(null);
        if (transformer == null || substation == null || !substationHasRoom(newSubstationId)
                || Transformer.calculateDistance(substation.getX(), substation.getY(), transformer.getX(), transformer.getY()) > Substation.MAX_TRANSFORMER_DISTANCE) {
            return false;
        }
        transformer.changeSource(newSubstationId);
        transformers.save(transformer);
        return true;
    }

    @Transactional
    public boolean addCustomerToTransformer(int accountNumber, int transformerId) {
        Customer customer = customers.findById(accountNumber).orElse(null);
        Transformer transformer = transformers.findById(transformerId).orElse(null);
        if (customer == null || transformer == null || !transformerHasRoom(transformerId)
                || Transformer.calculateDistance(transformer.getX(), transformer.getY(), customer.getX(), customer.getY()) > Transformer.MAX_CUSTOMER_DISTANCE) {
            return false;
        }
        customer.changeSource(transformerId);
        customers.save(customer);
        return true;
    }

    @Transactional
    public boolean removePlant(int plantId) {
        if (!plants.existsById(plantId) || substations.countByPlantId(plantId) > 0) {
            return false;
        }
        plants.deleteById(plantId);
        return true;
    }

    @Transactional
    public boolean removeSubstation(int substationId) {
        if (!substations.existsById(substationId) || transformers.countBySubstationId(substationId) > 0) {
            return false;
        }
        substations.deleteById(substationId);
        return true;
    }

    @Transactional
    public boolean removeTransformer(int transformerId) {
        if (!transformers.existsById(transformerId) || customers.countByTransformerId(transformerId) > 0) {
            return false;
        }
        transformers.deleteById(transformerId);
        return true;
    }

    @Transactional
    public boolean removeCustomerFromTransformer(int accountNumber) {
        Customer customer = customers.findById(accountNumber).orElse(null);
        if (customer == null) {
            return false;
        }
        customer.disconnectTransformer();
        customers.save(customer);
        return true;
    }

    @Transactional
    public boolean deliverPower(int accountNumber, double kWh) {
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
}
