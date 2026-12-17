package org.example.entity;

import java.time.LocalDateTime;

public class Alert {

    private int alertId;
    private int patientId;
    private String severity;
    private LocalDateTime triggeredAt;
    private String status;
    private String acknowledgedBy;

    public Alert() {
        this.triggeredAt = LocalDateTime.now();
        this.status = "Open";
    }

    public Alert(int alertId, int patientId, String severity,
                 LocalDateTime triggeredAt, String status,
                 String acknowledgedBy) {
        setAlertId(alertId);
        setPatientId(patientId);
        setSeverity(severity);
        setTriggeredAt(triggeredAt);
        setStatus(status);
        setAcknowledgedBy(acknowledgedBy);
    }

    public int getAlertId() {
        return alertId;
    }

    public void setAlertId(int alertId) {
        if (alertId <= 0) {
            throw new IllegalArgumentException("Alert ID must be positive");
        }
        this.alertId = alertId;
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

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        if (severity == null || severity.trim().isEmpty()) {
            throw new IllegalArgumentException("Severity cannot be empty");
        }
        this.severity = severity;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public void setTriggeredAt(LocalDateTime triggeredAt) {
        if (triggeredAt == null) {
            throw new IllegalArgumentException("Triggered time cannot be null");
        }
        this.triggeredAt = triggeredAt;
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

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public void setAcknowledgedBy(String acknowledgedBy) {
        if (acknowledgedBy != null && acknowledgedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Acknowledged by cannot be empty");
        }
        this.acknowledgedBy = acknowledgedBy;
    }

    @Override
    public String toString() {
        return "Alert ID: " + alertId +
                ", Patient ID: " + patientId +
                ", Severity: " + severity +
                ", Triggered At: " + triggeredAt +
                ", Status: " + status +
                ", Acknowledged By: " + acknowledgedBy;
    }
}


