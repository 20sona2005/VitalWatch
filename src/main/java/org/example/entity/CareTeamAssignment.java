package org.example.entity;

import java.time.LocalDateTime;

public class CareTeamAssignment {

    private int assignmentId;
    private int patientId;
    private int nurseId;
    private LocalDateTime assignedFrom;

    public CareTeamAssignment() {
        this.assignedFrom = LocalDateTime.now();
    }

    public CareTeamAssignment(int assignmentId, int patientId,
                              int nurseId, LocalDateTime assignedFrom) {
        setAssignmentId(assignmentId);
        setPatientId(patientId);
        setNurseId(nurseId);
        setAssignedFrom(assignedFrom);
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        if (assignmentId <= 0) {
            throw new IllegalArgumentException(
                    "Assignment ID must be positive"
            );
        }
        this.assignmentId = assignmentId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        if (patientId <= 0) {
            throw new IllegalArgumentException(
                    "Patient ID must be positive"
            );
        }
        this.patientId = patientId;
    }

    public int getNurseId() {
        return nurseId;
    }

    public void setNurseId(int nurseId) {
        if (nurseId <= 0) {
            throw new IllegalArgumentException(
                    "Nurse ID must be positive"
            );
        }
        this.nurseId = nurseId;
    }

    public LocalDateTime getAssignedFrom() {
        return assignedFrom;
    }

    public void setAssignedFrom(LocalDateTime assignedFrom) {
        if (assignedFrom == null) {
            throw new IllegalArgumentException(
                    "Assignment date cannot be null"
            );
        }
        this.assignedFrom = assignedFrom;
    }

    @Override
    public String toString() {
        return "Assignment ID: " + assignmentId +
                ", Patient ID: " + patientId +
                ", Nurse ID: " + nurseId +
                ", Assigned From: " + assignedFrom;
    }
}

