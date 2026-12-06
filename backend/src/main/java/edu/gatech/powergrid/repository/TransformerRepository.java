package edu.gatech.powergrid.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import edu.gatech.powergrid.model.Transformer;

public interface TransformerRepository extends CrudRepository<Transformer, Integer> {
    long countBySubstationId(int substationId);

    List<Transformer> findBySubstationId(int substationId);
}
