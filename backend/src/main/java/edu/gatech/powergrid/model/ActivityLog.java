package edu.gatech.powergrid.model;

import java.util.ArrayList;
import java.util.List;

public class ActivityLog {
    private List<ActivityRecord> activityRecords = new ArrayList<>();
    private int nextRecordId = 1;

    public void logActivity(String activity, int userId, String timestamp) {
        ActivityRecord newRecord = new ActivityRecord(activity, userId, timestamp);
        activityRecords.add(newRecord);
        nextRecordId++;
    }

    // add filters so only certain users can read activity logs
    public List<ActivityRecord> getActivityRecords() {
        return activityRecords;
    }
}
