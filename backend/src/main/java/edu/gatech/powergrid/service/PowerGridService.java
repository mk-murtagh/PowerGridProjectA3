package edu.gatech.powergrid.service;

import org.springframework.stereotype.Service;

import edu.gatech.powergrid.model.PowerCompany;
import edu.gatech.powergrid.repository.PowerCompanyRepository;

@Service
public class PowerGridService {
    private final PowerCompanyRepository companies;

    private boolean running;

    public PowerGridService(PowerCompanyRepository companies) {
        this.companies = companies;
    }

    public void start() {
        running = true;
    }

    public void stop() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public PowerCompany createCompany(String longName, String shortName, double rate) {
        if (companies.existsByShortName(shortName)) {
            return null;
        }
        return companies.save(new PowerCompany(longName, shortName, rate));
    }
}
