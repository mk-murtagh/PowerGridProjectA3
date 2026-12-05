package edu.gatech.powergrid.repository;

import org.springframework.data.repository.CrudRepository;

import edu.gatech.powergrid.model.PowerCompany;

public interface PowerCompanyRepository extends CrudRepository<PowerCompany, Integer> {
    boolean existsByShortName(String shortName);
}
