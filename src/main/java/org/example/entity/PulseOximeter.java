package org.example.entity;

public class PulseOximeter extends Device {

    public PulseOximeter() {
        super();
        setDeviceType("PulseOximeter");
    }

    public PulseOximeter(int deviceId, int patientId, String status) {
        super(deviceId, patientId, "PulseOximeter", status);
    }

    @Override
    public double calculateWeightedScore(double readingValue) {

        if (readingValue <= 0 || readingValue > 100) {
            throw new IllegalArgumentException(
                    "SpO2 must be between 1 and 100"
            );
        }

        return (100 - readingValue) * 0.6;
    }
}
