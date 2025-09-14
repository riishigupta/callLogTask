package com.calllogtask.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "call_logs")
public class CallLogEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String phoneNumber;
    private String contactName;
    private int callType;
    private long duration;
    private long date;
    private boolean syncedWithSystem;
    
    public CallLogEntity() {}
    
    @Ignore
    public CallLogEntity(String phoneNumber, String contactName, int callType, long duration, long date) {
        this.phoneNumber = phoneNumber;
        this.contactName = contactName;
        this.callType = callType;
        this.duration = duration;
        this.date = date;
        this.syncedWithSystem = false;
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    
    public int getCallType() { return callType; }
    public void setCallType(int callType) { this.callType = callType; }
    
    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }
    
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    
    public boolean isSyncedWithSystem() { return syncedWithSystem; }
    public void setSyncedWithSystem(boolean syncedWithSystem) { this.syncedWithSystem = syncedWithSystem; }
}
