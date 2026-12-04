package edu.gatech.powergrid.model;

public class ActivityRecord {
    private String activity;
    private int userId;
    private String timestamp;

    public ActivityRecord(String activity, int userId, String timestamp) {
        this.activity = activity;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
