package edu.gatech.powergrid.repository;

import org.springframework.data.repository.CrudRepository;
import edu.gatech.powergrid.model.User;

public interface UserRepository extends CrudRepository<User, Integer> {
    
}
