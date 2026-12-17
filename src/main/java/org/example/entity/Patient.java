package org.example.entity;

public class Patient {

    private int patientId;
    private String firstName;
    private String lastName;
    private int wardId;
    private String status;

    public Patient() {
        this.status = "Monitored";
    }

    public Patient(int patientId, String firstName, String lastName,
                   int wardId, String status) {
        setPatientId(patientId);
        setFirstName(firstName);
        setLastName(lastName);
        setWardId(wardId);
        setStatus(status);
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

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        this.lastName = lastName;
    }

    public int getWardId() {
        return wardId;
    }

    public void setWardId(int wardId) {
        if (wardId <= 0) {
            throw new IllegalArgumentException("Ward ID must be positive");
        }
        this.wardId = wardId;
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

    @Override
    public String toString() {
        return "Patient ID: " + patientId +
                ", Name: " + firstName + " " + lastName +
                ", Ward ID: " + wardId +
                ", Status: " + status;
    }
}
