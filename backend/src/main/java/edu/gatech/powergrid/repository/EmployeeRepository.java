package edu.gatech.powergrid.repository;

import org.springframework.data.repository.CrudRepository;
import edu.gatech.powergrid.model.Employee;

public interface EmployeeRepository extends CrudRepository<Employee, Integer> {
    
}
