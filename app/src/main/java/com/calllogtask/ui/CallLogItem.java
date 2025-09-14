package com.calllogtask.ui;

public class CallLogItem {
    private String phoneNumber;
    private String contactName;
    private int callType;
    private long duration;
    private long date;
    
    public CallLogItem(String phoneNumber, String contactName, int callType, long duration, long date) {
        this.phoneNumber = phoneNumber;
        this.contactName = contactName;
        this.callType = callType;
        this.duration = duration;
        this.date = date;
    }
    
    public String getPhoneNumber() { return phoneNumber; }
    public String getContactName() { return contactName; }
    public int getCallType() { return callType; }
    public long getDuration() { return duration; }
    public long getDate() { return date; }
}
