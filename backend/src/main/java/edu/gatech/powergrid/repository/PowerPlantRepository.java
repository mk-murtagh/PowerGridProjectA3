package edu.gatech.powergrid.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import edu.gatech.powergrid.model.PowerPlant;

public interface PowerPlantRepository extends CrudRepository<PowerPlant, Integer> {
    List<PowerPlant> findByCompanyId(int companyId);
}
