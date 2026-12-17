package org.example.entity;

public class HeartRateMonitor extends Device {

    public HeartRateMonitor() {
        super();
        setDeviceType("HeartRateMonitor");
    }

    public HeartRateMonitor(int deviceId, int patientId, String status) {
        super(deviceId, patientId, "HeartRateMonitor", status);
    }

    @Override
    public double calculateWeightedScore(double readingValue) {

        if (readingValue <= 0) {
            throw new IllegalArgumentException("Heart rate must be positive");
        }

        return readingValue * 0.4;
    }
}

