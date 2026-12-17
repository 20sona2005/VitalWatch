
package org.example.dao;

import org.example.entity.*;
import org.example.exception.PatientNotFoundException;
import org.example.exception.DeviceOfflineException;
import org.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VitalWatchServiceImpl implements IVitalWatchService {

    private static Connection connection;

    public VitalWatchServiceImpl() throws SQLException {
        connection = DBConnection.getConnection();
    }

    // 1. Enroll Patient
    @Override
    public void EnrollPatient(Patient patient) {

        String sql = "INSERT INTO Patient "
                + "(FirstName, LastName, WardID, Status) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, patient.getFirstName());
            ps.setString(2, patient.getLastName());
            ps.setInt(3, patient.getWardId());
            ps.setString(4, patient.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient enrolled successfully.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // 2. Assign Device
    @Override
    public void AssignDevice(int patientId, Device device)
            throws PatientNotFoundException {

        String checkSql =
                "SELECT PatientID FROM Patient WHERE PatientID = ?";

        try (PreparedStatement checkPs =
                     connection.prepareStatement(checkSql)) {

            checkPs.setInt(1, patientId);

            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    throw new PatientNotFoundException("Patient not found.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        String sql = "UPDATE Device SET PatientID = ?, DeviceType = ?, "
                + "Status = ? WHERE DeviceID = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setString(2, device.getDeviceType());
            ps.setString(3, device.getStatus());
            ps.setInt(4, device.getDeviceId());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Device assigned successfully.");
            } else {
                System.out.println("Device not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 3. Record Vital Reading
    @Override
    public void RecordVitalReading(int deviceId, String vitalType,
                                   double value, LocalDateTime recordedAt)
            throws PatientNotFoundException, DeviceOfflineException {

        String checkSql =
                "SELECT PatientID, Status FROM Device WHERE DeviceID = ?";

        try (PreparedStatement checkPs =
                     connection.prepareStatement(checkSql)) {

            checkPs.setInt(1, deviceId);

            try (ResultSet rs = checkPs.executeQuery()) {

                if (!rs.next()) {
                    throw new PatientNotFoundException(
                            "Device or patient not found.");
                }

                String status = rs.getString("Status");

                if (!status.equalsIgnoreCase("Active")) {
                    throw new DeviceOfflineException("Device is offline.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        String sql = "INSERT INTO VitalReading "
                + "(DeviceID, VitalType, ReadingValue, RecordedAt) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, deviceId);
            ps.setString(2, vitalType);
            ps.setDouble(3, value);
            ps.setTimestamp(4, Timestamp.valueOf(recordedAt));

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Vital reading recorded successfully.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 4. Compute Early Warning Score

    @Override
    public double ComputeEarlyWarningScore(int patientId)
            throws PatientNotFoundException {

        String checkSql =
                "SELECT PatientID FROM Patient WHERE PatientID = ?";

        try (PreparedStatement checkPs =
                     connection.prepareStatement(checkSql)) {

            checkPs.setInt(1, patientId);

            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    throw new PatientNotFoundException("Patient not found.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

        double totalScore = 0;
        int count = 0;
        LocalDateTime latestReadingTime = null;

        String sql = "SELECT vr.VitalType, vr.ReadingValue, vr.RecordedAt "
                + "FROM VitalReading vr "
                + "JOIN Device d ON vr.DeviceID = d.DeviceID "
                + "WHERE d.PatientID = ? AND d.Status = 'Active' "
                + "ORDER BY vr.RecordedAt DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                HeartRateMonitor heartRateMonitor =
                        new HeartRateMonitor();

                PulseOximeter pulseOximeter =
                        new PulseOximeter();

                while (rs.next()) {

                    String vitalType = rs.getString("VitalType");
                    double value = rs.getDouble("ReadingValue");

                    if (latestReadingTime == null) {
                        latestReadingTime = rs.getTimestamp("RecordedAt")
                                .toLocalDateTime();
                    }

                    if (vitalType.equalsIgnoreCase("HeartRate")) {

                        totalScore +=
                                heartRateMonitor.calculateWeightedScore(value);
                        count++;

                    } else if (vitalType.equalsIgnoreCase("SpO2")) {

                        totalScore +=
                                pulseOximeter.calculateWeightedScore(value);
                        count++;
                    }
                }
            }

            if (count > 0) {
                return totalScore / count;
            }

            return 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }


    // 5. Raise Clinical Alert

    @Override
    public void RaiseClinicalAlert(int patientId, double score)
            throws PatientNotFoundException {

        LocalDateTime alertTriggeredAt = LocalDateTime.now();

        String checkSql =
                "SELECT PatientID FROM Patient WHERE PatientID = ?";

        try (PreparedStatement checkPs =
                     connection.prepareStatement(checkSql)) {

            checkPs.setInt(1, patientId);

            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    throw new PatientNotFoundException("Patient not found.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        String severity;

        if (score >= 30) {
            severity = "Critical";
        } else if (score >= 20) {
            severity = "High";
        } else if (score >= 10) {
            severity = "Medium";
        } else {
            severity = "Low";
        }

        // Prevent duplicate open Critical alerts
        if (severity.equals("Critical")) {

            String duplicateSql =
                    "SELECT COUNT(*) FROM Alert " +
                            "WHERE PatientID = ? AND Severity = 'Critical' " +
                            "AND Status = 'Open'";

            try (PreparedStatement duplicatePs =
                         connection.prepareStatement(duplicateSql)) {

                duplicatePs.setInt(1, patientId);

                try (ResultSet rs = duplicatePs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println(
                                "An open Critical alert already exists for Patient ID: "
                                        + patientId
                        );
                        return;
                    }
                }

            } catch (SQLException e) {
                e.printStackTrace();
                return;
            }
        }

        String sql = "INSERT INTO Alert " +
                "(PatientID, Severity, TriggeredAt, Status) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setString(2, severity);
            ps.setTimestamp(3, Timestamp.valueOf(alertTriggeredAt));
            ps.setString(4, "Open");

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println("Clinical alert raised successfully.");

                if (severity.equals("Critical")) {

                    ClinicalAlertNotifier notifier =
                            new ClinicalAlertNotifier();

                    notifier.sendCriticalAlert(
                            patientId,
                            "Critical health condition detected. Immediate attention required."
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        double responseTime = 0;

        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT MAX(RecordedAt) AS LatestReading " +
                        "FROM VitalReading vr " +
                        "JOIN Device d ON vr.DeviceID = d.DeviceID " +
                        "WHERE d.PatientID = ?")) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getTimestamp("LatestReading") != null) {

                    LocalDateTime readingTime =
                            rs.getTimestamp("LatestReading").toLocalDateTime();

                    responseTime = Duration.between(
                            readingTime,
                            alertTriggeredAt
                    ).toMillis();

                    System.out.println(
                            "Alert Response Time: " + responseTime + " milliseconds"
                    );

                    if (responseTime < 5000 && responseTime >= 0) {
                        System.out.println("Response time requirement satisfied.");
                    } else {
                        System.out.println("Response time requirement not satisfied.");
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }




    // 6. Acknowledge Alert
    @Override
    public void AcknowledgeAlert(int alertId, int nurseId,
                                 LocalDateTime acknowledgedAt) {

        String sql = "UPDATE Alert SET AcknowledgedBy = ?, "
                + "Status = 'Acknowledged' WHERE AlertID = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, nurseId);
            ps.setInt(2, alertId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Alert acknowledged successfully.");
            } else {
                System.out.println("Alert not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 7. Resolve Alert
    @Override
    public void ResolveAlert(int alertId) {

        String sql =
                "UPDATE Alert SET Status = 'Resolved' WHERE AlertID = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, alertId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Alert resolved successfully.");
            } else {
                System.out.println("Alert not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // 8. Get Five Most Recent Alerts
    public List<Alert> GetRecentAlerts() {

        List<Alert> alerts = new ArrayList<>();

        String sql = "SELECT * FROM Alert "
                + "ORDER BY TriggeredAt DESC LIMIT 5";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Alert alert = new Alert();

                alert.setAlertId(rs.getInt("AlertID"));
                alert.setPatientId(rs.getInt("PatientID"));
                alert.setSeverity(rs.getString("Severity"));
                alert.setTriggeredAt(
                        rs.getTimestamp("TriggeredAt").toLocalDateTime()
                );
                alert.setStatus(rs.getString("Status"));

                int nurseId = rs.getInt("AcknowledgedBy");

                if (rs.wasNull()) {
                    alert.setAcknowledgedBy(null);
                } else {
                    alert.setAcknowledgedBy(String.valueOf(nurseId));
                }

                alerts.add(alert);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return alerts;
    }


    // 9. Discharge Patient
    @Override
    public void DischargePatient(int patientId)
            throws PatientNotFoundException {

        String sql = "UPDATE Patient SET Status = 'Discharged' "
                + "WHERE PatientID = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                String deviceSql = "UPDATE Device SET Status = 'Inactive' "
                        + "WHERE PatientID = ?";

                try (PreparedStatement devicePs =
                             connection.prepareStatement(deviceSql)) {

                    devicePs.setInt(1, patientId);
                    devicePs.executeUpdate();
                }

                System.out.println(
                        "Patient discharged and associated devices deactivated.");

            } else {
                throw new PatientNotFoundException("Patient not found.");
            }

        } catch (PatientNotFoundException e) {
            throw e;
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 10. GetDevicePatientMapping

    public Map<Integer, Integer> GetDevicePatientMapping() {

        Map<Integer, Integer> devicePatientMap = new HashMap<>();

        String sql = "SELECT DeviceID, PatientID FROM Device "
                + "WHERE Status = 'Active'";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                devicePatientMap.put(
                        rs.getInt("DeviceID"),
                        rs.getInt("PatientID")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return devicePatientMap;
    }

    // 11.GetDeviceNurseMapping

    @Override
    public Map<Integer, Integer> GetDeviceNurseMapping() {

        Map<Integer, Integer> deviceNurseMap = new HashMap<>();

        String sql = "SELECT d.DeviceID, c.NurseID " +
                "FROM Device d " +
                "JOIN CareTeamAssignment c " +
                "ON d.PatientID = c.PatientID " +
                "WHERE d.Status = 'Active'";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                deviceNurseMap.put(
                        rs.getInt("DeviceID"),
                        rs.getInt("NurseID")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return deviceNurseMap;
    }

}
