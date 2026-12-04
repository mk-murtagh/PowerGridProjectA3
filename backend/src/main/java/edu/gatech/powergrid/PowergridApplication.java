package edu.gatech.powergrid;

import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.gatech.powergrid.model.RandomNumber;
import edu.gatech.powergrid.repository.RandomNumberRepository;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "http://localhost:3001")
public class PowergridApplication {

    // NOTE: autowired is a special annotation provided by the spring framework 
    // for enable dependency injection
    @Autowired
    private RandomNumberRepository repository;
    
    public static void main(String[] args) {
	    SpringApplication.run(PowergridApplication.class, args);
    }


    @GetMapping("/random")
    public RandomNumber random() {
        Random rand = new Random();
        RandomNumber num = new RandomNumber(rand.nextInt());
        repository.save(num);
        return num;
    }

    @GetMapping("/list")
    public List<RandomNumber> list() {
        return repository.findAll();
    }
}
