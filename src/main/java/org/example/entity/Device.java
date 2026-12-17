package org.example.entity;

public abstract class Device {

    private int deviceId;
    private int patientId;
    private String deviceType;
    private String status;

    public Device() {
        this.status = "Active";
    }

    public Device(int deviceId, int patientId,
                  String deviceType, String status) {
        setDeviceId(deviceId);
        setPatientId(patientId);
        setDeviceType(deviceType);
        setStatus(status);
    }

    public int getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(int deviceId) {
        if (deviceId <= 0) {
            throw new IllegalArgumentException("Device ID must be positive");
        }
        this.deviceId = deviceId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        if (patientId <= 0) {
            throw new IllegalArgumentException("Patient ID must be positive");
        }
        this.patientId = patientId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        if (deviceType == null || deviceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Device type cannot be empty");
        }
        this.deviceType = deviceType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        this.status = status;
    }

    public abstract double calculateWeightedScore(double readingValue);

    @Override
    public String toString() {
        return "Device ID: " + deviceId +
                ", Patient ID: " + patientId +
                ", Device Type: " + deviceType +
                ", Status: " + status;
    }
}
