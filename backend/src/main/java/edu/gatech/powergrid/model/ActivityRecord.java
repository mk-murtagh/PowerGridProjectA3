package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
public class ActivityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recordId;

    private int companyId;
    private int userId;
    private String activity;
    private String timestamp;

    protected ActivityRecord() {}

    public ActivityRecord(int companyId, int userId, String activity, String timestamp) {
        this.companyId = companyId;
        this.userId = userId;
        this.activity = activity;
        this.timestamp = timestamp;
    }

    public Long getRecordId() 
    { 
        return recordId; 
    }

    public int getCompanyId() 
    { 
        return companyId; 
    }
    
    public int getUserId() 
    { 
        return userId; 
    }
    
    public String getActivity() 
    { 
        return activity; 
    }
    
    public String getTimestamp() 
    { 
        return timestamp; 
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }


    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
