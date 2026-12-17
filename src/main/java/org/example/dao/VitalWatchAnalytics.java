package org.example.dao;

import org.example.entity.Alert;
import org.example.entity.Device;
import org.example.entity.Patient;

import java.util.*;
import java.util.stream.Collectors;

public class VitalWatchAnalytics {

    public List<Patient> GetPatientsByStatus(List<Patient> patients, String status) {

        return patients.stream()
                .filter(patient -> patient.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public Map<String, Long> GetOpenAlertCountBySeverity(List<Alert> alerts) {

        return alerts.stream()
                .filter(alert -> alert.getStatus().equalsIgnoreCase("Open"))
                .collect(Collectors.groupingBy(
                        Alert::getSeverity,
                        Collectors.counting()
                ));
    }

    public List<Device> GetDisconnectedDevices(List<Device> devices) {

        return devices.stream()
                .filter(device -> device.getStatus().equalsIgnoreCase("Inactive"))
                .collect(Collectors.toList());
    }

    public Map<Integer, Double> GetHighestRiskWards(Map<Integer, Double> wardRiskScores) {

        return wardRiskScores.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}

