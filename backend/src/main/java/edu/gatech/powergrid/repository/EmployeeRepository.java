package edu.gatech.powergrid.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import edu.gatech.powergrid.model.Employee;

public interface EmployeeRepository extends CrudRepository<Employee, Integer> {
    List<Employee> findByCompanyId(int companyId);
}
