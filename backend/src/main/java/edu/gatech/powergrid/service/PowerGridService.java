package edu.gatech.powergrid.service;

import org.springframework.stereotype.Service;

import edu.gatech.powergrid.model.ActivityLog;
import edu.gatech.powergrid.model.PowerCompany;
import edu.gatech.powergrid.repository.PowerCompanyRepository;
import jakarta.transaction.Transactional;

@Service
public class PowerGridService {
    private final PowerCompanyRepository companies;
    private final ActivityLog activityLog;

    private boolean running;

    public PowerGridService(PowerCompanyRepository companies, ActivityLog activityLog) {
        this.companies = companies;
        this.activityLog = activityLog;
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
 
    @Transactional
    public PowerCompany createCompany(String longName, String shortName, double rate, int userId) {
        if (companies.existsByShortName(shortName)) {
            return null;
        }
        PowerCompany company = companies.save(new PowerCompany(longName, shortName, rate));
        activityLog.logActivity(company.getCompanyId(), userId, "Created company " + company.getLongName());
        return company;
    }
}
