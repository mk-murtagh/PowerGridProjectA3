package edu.gatech.powergrid.model;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.gatech.powergrid.repository.ActivityRecordRepository;

@Service
public class ActivityLog {
    private final ActivityRecordRepository records;

    public ActivityLog(ActivityRecordRepository records) {
        this.records = records;
    }

    public void logActivity(int companyID, int userId, String activity) {
        ActivityRecord newRecord = new ActivityRecord(companyID, userId, activity, Instant.now().toString());
        records.save(newRecord);
    }

    public List<ActivityRecord> getActivityRecords(int companyId) {
        return records.findByCompanyIdOrderByRecordIdDesc(companyId);
    }
}
