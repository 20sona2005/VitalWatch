
package org.example;

import org.example.entity.Patient;
import org.example.entity.HeartRateMonitor;
import org.example.entity.PulseOximeter;
import org.example.exception.PatientNotFoundException;
import org.example.exception.DeviceOfflineException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VitalWatchBasicTest {

    // 1. Patient default constructor
    @Test
    void testPatientDefaultStatus() {
        Patient patient = new Patient();
        assertEquals("Monitored", patient.getStatus());
    }

    // 2. Patient parameterized constructor
    @Test
    void testPatientConstructor() {
        Patient patient = new Patient(
                1, "Arun", "Kumar", 2, "Monitored");

        assertEquals(1, patient.getPatientId());
        assertEquals("Arun", patient.getFirstName());
        assertEquals("Kumar", patient.getLastName());
        assertEquals(2, patient.getWardId());
        assertEquals("Monitored", patient.getStatus());
    }

    // 3. Patient ID setter and getter
    @Test
    void testPatientId() {
        Patient patient = new Patient();
        patient.setPatientId(10);
        assertEquals(10, patient.getPatientId());
    }

    // 4. First name setter and getter
    @Test
    void testFirstName() {
        Patient patient = new Patient();
        patient.setFirstName("Priya");
        assertEquals("Priya", patient.getFirstName());
    }

    // 5. Last name setter and getter
    @Test
    void testLastName() {
        Patient patient = new Patient();
        patient.setLastName("Sharma");
        assertEquals("Sharma", patient.getLastName());
    }

    // 6. Ward ID setter and getter
    @Test
    void testWardId() {
        Patient patient = new Patient();
        patient.setWardId(3);
        assertEquals(3, patient.getWardId());
    }

    // 7. Status setter and getter
    @Test
    void testPatientStatus() {
        Patient patient = new Patient();
        patient.setStatus("Discharged");
        assertEquals("Discharged", patient.getStatus());
    }

    // 8. Patient toString method
    @Test
    void testPatientToString() {
        Patient patient = new Patient(
                1, "Arun", "Kumar", 2, "Monitored");

        assertTrue(patient.toString().contains("Arun Kumar"));
    }

    // 9. Invalid patient ID
    @Test
    void testInvalidPatientId() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setPatientId(0));

        assertThrows(IllegalArgumentException.class,
                () -> patient.setPatientId(-1));
    }

    // 10. Null first name
    @Test
    void testNullFirstName() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setFirstName(null));
    }

    // 11. Empty first name
    @Test
    void testEmptyFirstName() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setFirstName(" "));
    }

    // 12. Null last name
    @Test
    void testNullLastName() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setLastName(null));
    }

    // 13. Empty last name
    @Test
    void testEmptyLastName() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setLastName(" "));
    }

    // 14. Invalid ward ID
    @Test
    void testInvalidWardId() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setWardId(0));

        assertThrows(IllegalArgumentException.class,
                () -> patient.setWardId(-1));
    }

    // 15. Invalid patient status
    @Test
    void testInvalidPatientStatus() {
        Patient patient = new Patient();

        assertThrows(IllegalArgumentException.class,
                () -> patient.setStatus(null));

        assertThrows(IllegalArgumentException.class,
                () -> patient.setStatus(" "));
    }

    // 16. Heart rate weighted score
    @Test
    void testHeartRateWeightedScore() {
        HeartRateMonitor monitor = new HeartRateMonitor();

        assertEquals(32.0,
                monitor.calculateWeightedScore(80), 0.001);
    }

    // 17. Heart rate weighted score for another value
    @Test
    void testHeartRateAnotherScore() {
        HeartRateMonitor monitor = new HeartRateMonitor();

        assertEquals(40.0,
                monitor.calculateWeightedScore(100), 0.001);
    }

    // 18. Zero heart rate validation
    @Test
    void testZeroHeartRate() {
        HeartRateMonitor monitor = new HeartRateMonitor();

        assertThrows(IllegalArgumentException.class,
                () -> monitor.calculateWeightedScore(0));
    }

    // 19. Negative heart rate validation
    @Test
    void testNegativeHeartRate() {
        HeartRateMonitor monitor = new HeartRateMonitor();

        assertThrows(IllegalArgumentException.class,
                () -> monitor.calculateWeightedScore(-10));
    }

    // 20. Pulse oximeter weighted score
    @Test
    void testPulseOximeterWeightedScore() {
        PulseOximeter monitor = new PulseOximeter();

        assertEquals(1.2,
                monitor.calculateWeightedScore(98), 0.001);
    }

    // 21. Pulse oximeter another score
    @Test
    void testPulseOximeterAnotherScore() {
        PulseOximeter monitor = new PulseOximeter();

        assertEquals(6.0,
                monitor.calculateWeightedScore(90), 0.001);
    }

    // 22. Zero SpO2 validation
    @Test
    void testZeroSpO2() {
        PulseOximeter monitor = new PulseOximeter();

        assertThrows(IllegalArgumentException.class,
                () -> monitor.calculateWeightedScore(0));
    }

    // 23. SpO2 above 100 validation
    @Test
    void testHighSpO2() {
        PulseOximeter monitor = new PulseOximeter();

        assertThrows(IllegalArgumentException.class,
                () -> monitor.calculateWeightedScore(101));
    }

    // 24. Patient not found exception
    @Test
    void testPatientNotFoundException() {
        PatientNotFoundException exception =
                new PatientNotFoundException("Patient not found");

        assertEquals("Patient not found", exception.getMessage());
    }

    // 25. Device offline exception
    @Test
    void testDeviceOfflineException() {
        DeviceOfflineException exception =
                new DeviceOfflineException("Device is offline");

        assertEquals("Device is offline", exception.getMessage());
    }
}
