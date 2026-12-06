package edu.gatech.powergrid.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import edu.gatech.powergrid.model.EquipmentIssue;

public interface EquipmentIssueRepository extends CrudRepository<EquipmentIssue, Integer> {
    List<EquipmentIssue> findByCompanyId(int companyId);
}
