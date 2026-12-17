package org.example.entity;

import java.time.LocalDateTime;

public class VitalReading {

    private int readingId;
    private int deviceId;
    private String vitalType;
    private double readingValue;
    private LocalDateTime recordedAt;

    public VitalReading() {
        this.recordedAt = LocalDateTime.now();
    }

    public VitalReading(int readingId, int deviceId, String vitalType,
                        double readingValue, LocalDateTime recordedAt) {
        setReadingId(readingId);
        setDeviceId(deviceId);
        setVitalType(vitalType);
        setReadingValue(readingValue);
        setRecordedAt(recordedAt);
    }

    public int getReadingId() {
        return readingId;
    }

    public void setReadingId(int readingId) {
        if (readingId <= 0) {
            throw new IllegalArgumentException("Reading ID must be positive");
        }
        this.readingId = readingId;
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

    public String getVitalType() {
        return vitalType;
    }

    public void setVitalType(String vitalType) {
        if (vitalType == null || vitalType.trim().isEmpty()) {
            throw new IllegalArgumentException("Vital type cannot be empty");
        }
        this.vitalType = vitalType;
    }

    public double getReadingValue() {
        return readingValue;
    }

    public void setReadingValue(double readingValue) {
        if (!Double.isFinite(readingValue) || readingValue <= 0) {
            throw new IllegalArgumentException("Reading value must be positive");
        }
        this.readingValue = readingValue;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        if (recordedAt == null) {
            throw new IllegalArgumentException("Recorded time cannot be null");
        }
        this.recordedAt = recordedAt;
    }

    @Override
    public String toString() {
        return "Reading ID: " + readingId +
                ", Device ID: " + deviceId +
                ", Vital Type: " + vitalType +
                ", Reading Value: " + readingValue +
                ", Recorded At: " + recordedAt;
    }
}


