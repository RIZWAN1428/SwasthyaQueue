package com.swasthyaqueue.backend.dto;

public class AlertEvent{
    private Long hospitalId;
    private String tokenNumber;
    private String departmentName;
//The empty constructor AlertEvent() {} is required — 
// Kafka's deserializer needs it to create the object from JSON. Without it, deserialization fails.
    public AlertEvent(){}

    public AlertEvent(Long hospitalId, String tokenNumber, String departmentName) {
        this.hospitalId = hospitalId;
        this.tokenNumber = tokenNumber;
        this.departmentName = departmentName;
    }
    
    public Long getHospitalId() { return hospitalId; }
    public String getTokenNumber() { return tokenNumber; }
    public String getDepartmentName() { return departmentName; }


}