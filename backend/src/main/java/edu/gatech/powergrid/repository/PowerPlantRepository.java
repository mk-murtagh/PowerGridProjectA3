package edu.gatech.powergrid.repository;

import org.springframework.data.repository.CrudRepository;

import edu.gatech.powergrid.model.PowerPlant;

public interface PowerPlantRepository extends CrudRepository<PowerPlant, Integer> {
}
