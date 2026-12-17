package org.example.dao;

import org.example.entity.HeartRateMonitor;
import org.example.entity.PulseOximeter;
import org.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WardRiskAggregator {

    public Map<Integer, Map<Integer, Double>> calculateWardRisk()
            throws SQLException {

        Connection connection = DBConnection.getConnection();

        Map<Integer, Map<Integer, List<ReadingData>>> wardData =
                new LinkedHashMap<>();

        String sql =
                "SELECT w.WardID, p.PatientID, "
                        + "vr.VitalType, vr.ReadingValue "
                        + "FROM Ward w "
                        + "JOIN Patient p ON w.WardID = p.WardID "
                        + "LEFT JOIN Device d ON p.PatientID = d.PatientID "
                        + "AND d.Status = 'Active' "
                        + "LEFT JOIN VitalReading vr ON d.DeviceID = vr.DeviceID "
                        + "ORDER BY w.WardID, p.PatientID";

        // Step 1: Fetch data from the database

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int wardId = rs.getInt("WardID");
                int patientId = rs.getInt("PatientID");

                wardData.putIfAbsent(wardId, new LinkedHashMap<>());

                Map<Integer, List<ReadingData>> patientData =
                        wardData.get(wardId);

                patientData.putIfAbsent(patientId, new ArrayList<>());

                String vitalType = rs.getString("VitalType");

                if (vitalType != null) {

                    double value = rs.getDouble("ReadingValue");

                    patientData.get(patientId).add(
                            new ReadingData(vitalType, value)
                    );
                }
            }
        }

        // Step 2: Create an executor for concurrent calculations

        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {

            Map<Integer, CompletableFuture<Map<Integer, Double>>> futures =
                    new HashMap<>();

            // Step 3: Calculate each ward's patient-risk summary concurrently

            for (Map.Entry<Integer, Map<Integer, List<ReadingData>>> entry
                    : wardData.entrySet()) {

                int wardId = entry.getKey();

                Map<Integer, List<ReadingData>> patientData =
                        entry.getValue();

                CompletableFuture<Map<Integer, Double>> future =
                        CompletableFuture.supplyAsync(() -> {

                            System.out.println(
                                    "Calculating risk for Ward: " + wardId
                            );

                            Map<Integer, Double> patientRiskScores =
                                    new LinkedHashMap<>();

                            HeartRateMonitor heartRateMonitor =
                                    new HeartRateMonitor();

                            PulseOximeter pulseOximeter =
                                    new PulseOximeter();

                            for (Map.Entry<Integer, List<ReadingData>> patient
                                    : patientData.entrySet()) {

                                double totalScore = 0;
                                int count = 0;

                                for (ReadingData reading : patient.getValue()) {

                                    if (reading.vitalType.equalsIgnoreCase(
                                            "HeartRate")) {

                                        totalScore +=
                                                heartRateMonitor
                                                        .calculateWeightedScore(
                                                                reading.value
                                                        );

                                        count++;

                                    } else if (reading.vitalType.equalsIgnoreCase(
                                            "SpO2")) {

                                        totalScore +=
                                                pulseOximeter
                                                        .calculateWeightedScore(
                                                                reading.value
                                                        );

                                        count++;
                                    }
                                }

                                double riskScore = 0;

                                if (count > 0) {
                                    riskScore = totalScore / count;
                                }

                                patientRiskScores.put(
                                        patient.getKey(), riskScore
                                );
                            }

                            return patientRiskScores;

                        }, executor);

                futures.put(wardId, future);
            }

            // Step 4: Wait until all ward calculations are completed

            CompletableFuture.allOf(
                    futures.values().toArray(new CompletableFuture[0])
            ).join();

            // Step 5: Collect all ward results

            Map<Integer, Map<Integer, Double>> result =
                    new LinkedHashMap<>();

            futures.forEach((wardId, future) ->
                    result.put(wardId, future.join())
            );

            return result;

        } finally {
            executor.shutdown();
        }
    }

    // Stores one vital reading

    private static class ReadingData {

        private String vitalType;
        private double value;

        public ReadingData(String vitalType, double value) {
            this.vitalType = vitalType;
            this.value = value;
        }
    }
}
