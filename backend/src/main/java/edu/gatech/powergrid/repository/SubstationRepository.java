package edu.gatech.powergrid.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import edu.gatech.powergrid.model.Substation;

public interface SubstationRepository extends CrudRepository<Substation, Integer> {
    long countByPlantId(int plantId);

    List<Substation> findByPlantId(int plantId);
}
