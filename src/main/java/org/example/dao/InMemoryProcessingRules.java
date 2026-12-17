package org.example.dao;

import org.example.entity.Device;
import org.example.entity.Patient;
import org.example.entity.VitalReading;

import java.util.ArrayList;
import java.util.List;


public class InMemoryProcessingRules {

    private List<Patient> patients = new ArrayList<>();
    private List<Device> devices = new ArrayList<>();
    private List<VitalReading> readings = new ArrayList<>();

    public void enrollPatient(Patient patient) {
        patients.add(patient);
        System.out.println("Patient enrolled successfully.");
    }

    public void assignDevice(Device device) {
        devices.add(device);
        System.out.println("Device assigned successfully.");
    }

    public void recordVitalReading(VitalReading reading) {
        boolean deviceExists = devices.stream()
                .anyMatch(device ->
                        device.getDeviceId() == reading.getDeviceId()
                                && device.getStatus().equalsIgnoreCase("Active"));

        if (deviceExists) {
            readings.add(reading);
            System.out.println("Vital reading recorded successfully.");
        } else {
            System.out.println("Device is not available.");
        }
    }

    public void displayRecords() {
        System.out.println("\nEnrolled Patients:");
        patients.forEach(System.out::println);

        System.out.println("\nAssigned Devices:");
        devices.forEach(System.out::println);

        System.out.println("\nVital Readings:");
        readings.forEach(System.out::println);
    }
}
