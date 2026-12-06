package edu.gatech.powergrid.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import edu.gatech.powergrid.model.Customer;

@Repository 
public interface CustomerRepository extends CrudRepository<Customer, Integer> {
    long countByTransformerId(int transformerId);

    List<Customer> findByCompanyId(int companyId);
}
