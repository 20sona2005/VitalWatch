
CREATE DATABASE  VitalWatch;

USE VitalWatch;


CREATE TABLE Ward
(
    WardID INT PRIMARY KEY AUTO_INCREMENT,
    WardName VARCHAR(100)
);



CREATE TABLE Patient
(
    PatientID INT PRIMARY KEY AUTO_INCREMENT,
    FirstName VARCHAR(50),
    LastName VARCHAR(50),
    WardID INT,
    Status VARCHAR(20) DEFAULT 'Monitored',
    
    FOREIGN KEY (WardID)
    REFERENCES Ward(WardID)
);



CREATE TABLE Device
(
    DeviceID INT PRIMARY KEY AUTO_INCREMENT,
    PatientID INT,
    DeviceType VARCHAR(30),
    Status VARCHAR(20) DEFAULT 'Active',

    FOREIGN KEY (PatientID)
    REFERENCES Patient(PatientID)
);



CREATE TABLE VitalReading
(
    ReadingID BIGINT PRIMARY KEY AUTO_INCREMENT,
    DeviceID INT,
    VitalType VARCHAR(20),
    ReadingValue DECIMAL(6,2),
    RecordedAt DATETIME(6),

    FOREIGN KEY (DeviceID)
    REFERENCES Device(DeviceID),

    INDEX idx_device_recorded (DeviceID, RecordedAt)
);



CREATE TABLE Alert
(
    AlertID INT PRIMARY KEY AUTO_INCREMENT,
    PatientID INT,
    Severity VARCHAR(20),
    TriggeredAt DATETIME(6),
    Status VARCHAR(20) DEFAULT 'Open',
    AcknowledgedBy INT,

    FOREIGN KEY (PatientID)
    REFERENCES Patient(PatientID)
);



CREATE TABLE CareTeamAssignment
(
    AssignmentID INT PRIMARY KEY AUTO_INCREMENT,
    PatientID INT,
    NurseID INT,
    AssignedFrom DATE,

    FOREIGN KEY (PatientID)
    REFERENCES Patient(PatientID)
);



INSERT INTO Ward (WardName) VALUES
('General Ward'),
('ICU'),
('Emergency Ward'),
('Cardiology Ward'),
('Neurology Ward'),
('Pediatric Ward'),
('Orthopedic Ward'),
('Surgical Ward'),
('Maternity Ward'),
('Recovery Ward');



INSERT INTO Patient (FirstName, LastName, WardID, Status) VALUES
('Arun', 'Kumar', 1, 'Monitored'),
('Priya', 'Sharma', 2, 'Monitored'),
('Rahul', 'Verma', 3, 'Monitored'),
('Sneha', 'Ravi', 4, 'Monitored'),
('Karthik', 'Raj', 5, 'Monitored'),
('Divya', 'Mohan', 6, 'Monitored'),
('Vijay', 'Kumar', 7, 'Monitored'),
('Ananya', 'Das', 8, 'Monitored'),
('Rohit', 'Singh', 9, 'Monitored'),
('Meena', 'Devi', 10, 'Monitored');



INSERT INTO Device (PatientID, DeviceType, Status) VALUES
(1, 'HeartRateMonitor', 'Active'),
(2, 'PulseOximeter', 'Active'),
(3, 'HeartRateMonitor', 'Active'),
(4, 'PulseOximeter', 'Active'),
(5, 'HeartRateMonitor', 'Active'),
(6, 'PulseOximeter', 'Active'),
(7, 'HeartRateMonitor', 'Active'),
(8, 'PulseOximeter', 'Active'),
(9, 'HeartRateMonitor', 'Active'),
(10, 'PulseOximeter', 'Active');



DELIMITER //

CREATE PROCEDURE InsertVitalReadings()

BEGIN

    DECLARE n INT DEFAULT 1;
    DECLARE v_device INT;
    DECLARE v_type VARCHAR(20);
    DECLARE v_value DECIMAL(6,2);

    WHILE n <= 200 DO

        SET v_device = MOD(n - 1, 10) + 1;

        SET v_type =
            CASE MOD(n, 3)
                WHEN 0 THEN 'HeartRate'
                WHEN 1 THEN 'SpO2'
                ELSE 'Temperature'
            END;

        SET v_value =
            CASE MOD(n, 3)
                WHEN 0 THEN 70 + MOD(n, 30)
                WHEN 1 THEN 95 + MOD(n, 5)
                ELSE 36.5 + MOD(n, 10) / 10
            END;

        INSERT INTO VitalReading
        (DeviceID, VitalType, ReadingValue, RecordedAt)

        VALUES
        (v_device, v_type, v_value, TIMESTAMPADD(MINUTE, n, NOW(6)));

        SET n = n + 1;

    END WHILE;

END //

DELIMITER ;

Call InsertVitalReadings();



INSERT INTO Alert
(PatientID, Severity, TriggeredAt, Status, AcknowledgedBy) VALUES
(1, 'Low', NOW(6), 'Open', 101),
(2, 'Medium', NOW(6), 'Open', 102),
(3, 'High', NOW(6), 'Open', 103),
(4, 'Critical', NOW(6), 'Open', 104),
(5, 'Low', NOW(6), 'Open', 105),
(6, 'Medium', NOW(6), 'Open', 106),
(7, 'High', NOW(6), 'Open', 107),
(8, 'Critical', NOW(6), 'Open', 108),
(9, 'Low', NOW(6), 'Open', 109),
(10, 'Medium', NOW(6), 'Open', 110);



INSERT INTO CareTeamAssignment
(PatientID, NurseID, AssignedFrom) VALUES
(1, 101, '2026-11-01'),
(2, 102, '2026-11-02'),
(3, 103, '2026-11-03'),
(4, 104, '2026-11-04'),
(5, 105, '2026-11-05'),
(6, 106, '2026-11-06'),
(7, 107, '2026-11-07'),
(8, 108, '2026-11-08'),
(9, 109, '2026-11-09'),
(10, 110, '2026-11-10');




SELECT * FROM Patient;
SELECT * FROM Ward;
SELECT * FROM Device;
SELECT * FROM VitalReading;
SELECT * FROM Alert;
SELECT * FROM CareTeamAssignment;

SELECT PatientID, FirstName, Status
FROM Patient;

SELECT DeviceID, DeviceType, Status
FROM Device;

SELECT AlertID, Severity, Status
FROM Alert;

INSERT INTO Patient
(PatientID, FirstName, LastName, WardID)
VALUES
(1, 'Duplicate', 'Patient', 1);

INSERT INTO Device
(PatientID, DeviceType, Status)
VALUES
(9999, 'PulseOximeter', 'Active');

INSERT INTO VitalReading
(DeviceID, VitalType, ReadingValue, RecordedAt)
VALUES
(9999, 'HeartRate', 80.00, NOW(6));

INSERT INTO Alert
(PatientID, Severity, TriggeredAt)
VALUES
(9999, 'High', NOW(6));

INSERT INTO CareTeamAssignment
(PatientID, NurseID, AssignedFrom)
VALUES
(9999, 101, '2026-11-22');

ALTER TABLE Alert
ADD COLUMN AcknowledgedAt DATETIME(6);

SELECT COUNT(*) AS TotalPatients FROM Patient;
SELECT COUNT(*) AS TotalWards FROM Ward;
SELECT COUNT(*) AS TotalDevices FROM Device;
SELECT COUNT(*) AS TotalReadings FROM VitalReading;
SELECT COUNT(*) AS TotalAlerts FROM Alert;
SELECT COUNT(*) AS TotalAssignments FROM CareTeamAssignment;

