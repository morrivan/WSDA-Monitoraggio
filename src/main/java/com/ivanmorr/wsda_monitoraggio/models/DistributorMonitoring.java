package com.ivanmorr.wsda_monitoraggio.models;

import java.time.LocalDateTime;

public class DistributorMonitoring {
    
    private String id;
    private String location;
    private Double latitude;
    private Double longitude;
    private String status; // ACTIVE, INACTIVE, SUSPENDED, FAULT
    private LocalDateTime lastHeartbeat;
    
    public DistributorMonitoring() {
    }
    
    public DistributorMonitoring(String id, String location, Double latitude, Double longitude, String status) {
        this.id = id;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getLocation() {
        return location;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public String getStatus() {
        return status;
    }
    
    public LocalDateTime getLastHeartbeat() {
        return lastHeartbeat;
    }
    
    // Setters
    public void setId(String id) {
        this.id = id;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setLastHeartbeat(LocalDateTime lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }
    
    @Override
    public String toString() {
        return "DistributorMonitoring{" +
                "id='" + id + '\'' +
                ", location='" + location + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", status='" + status + '\'' +
                ", lastHeartbeat=" + lastHeartbeat +
                '}';
    }
}
