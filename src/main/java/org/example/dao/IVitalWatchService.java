package org.example.dao;

import org.example.entity.Alert;
import org.example.entity.Device;
import org.example.entity.Patient;
import org.example.exception.DeviceOfflineException;
import org.example.exception.PatientNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface IVitalWatchService {

    void EnrollPatient(Patient patient);

    void AssignDevice(int patientId, Device device)
            throws PatientNotFoundException;

    void RecordVitalReading(int deviceId, String vitalType,
                            double value, LocalDateTime recordedAt)
            throws PatientNotFoundException, DeviceOfflineException;

    double ComputeEarlyWarningScore(int patientId)
            throws PatientNotFoundException;

    void RaiseClinicalAlert(int patientId, double score)
            throws PatientNotFoundException;

    void AcknowledgeAlert(int alertId, int nurseId,
                          LocalDateTime acknowledgedAt);

    void ResolveAlert(int alertId);

    List<Alert> GetRecentAlerts();

    void DischargePatient(int patientId)
            throws PatientNotFoundException;

    Map<Integer, Integer> GetDevicePatientMapping();

    Map<Integer, Integer> GetDeviceNurseMapping();
}

