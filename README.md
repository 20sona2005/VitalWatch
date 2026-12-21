# VitalWatch – Real-Time Patient Monitoring System

## 1. Project Overview

VitalWatch is a Java-based real-time patient monitoring system designed to monitor patients' vital signs, calculate early warning scores, and generate clinical alerts when abnormal health conditions are detected.

The system uses Java, JDBC, MySQL, multithreading, and JUnit 5 to support continuous vital reading collection, patient risk assessment, and clinical alert management.

## 2. Objectives

- Enroll and manage patients.
- Assign monitoring devices to patients.
- Record vital readings such as heart rate and oxygen saturation.
- Calculate Early Warning Scores (EWS).
- Generate clinical alerts based on patient risk levels.
- Allow nurses to acknowledge alerts and resolve them.
- Identify disconnected monitoring devices.
- Calculate patient risk summaries for different wards.
- Support concurrent processing of vital readings.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 26 | Application development |
| MySQL | Database management |
| JDBC | Database connectivity |
| Maven | Dependency and project management |
| JUnit 5 | Unit testing |
| IntelliJ IDEA | Development environment |
| Multithreading | Concurrent reading processing |
| CompletableFuture | Asynchronous notification and risk processing |

## 4. Project Modules

### Patient Management
- Enroll patients.
- Assign monitoring devices.
- Discharge patients.

### Vital Reading Management
- Record heart rate readings.
- Record SpO2 readings.
- Store readings in the MySQL database.

### Early Warning Score Calculation
- Calculate patient risk scores using weighted vital readings.
- Identify patients who require clinical attention.

### Clinical Alert Management
- Generate alerts based on risk scores.
- Acknowledge alerts.
- Resolve clinical alerts.
- Send critical notifications to assigned nurses and on-call physicians.

### Device Monitoring
- Monitor device reading activity.
- Identify disconnected devices when no readings are received for five minutes.
- Notify assigned nurses.

### Ward Risk Analytics
- Calculate patient risk scores concurrently.
- Generate ward-level patient risk summaries.
- Display recent clinical alerts.

### Real-Time Processing
- Use a BlockingQueue for vital reading processing.
- Use virtual threads for device reading producers.
- Process readings concurrently.
- Use CompletableFuture for asynchronous tasks.

## 5. Database Design

The project uses a MySQL database named `VitalWatch`.

The database contains the following tables:

1. Ward
2. Patient
3. Device
4. VitalReading
5. Alert
6. CareTeamAssignment

Foreign keys maintain relationships between patients, wards, devices, readings, alerts, and care team assignments.

## 6. Project Structure

```text
VitalWatch/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/example/
│   │   │       ├── dao/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── main/
│   │   │       └── util/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       └── java/
│           └── org/example/
│               └── VitalWatchBasicTest.java
│
├── pom.xml
├── .gitignore
└── README.md
```

## 7. Prerequisites

- Java JDK 26
- MySQL Server
- MySQL Workbench
- IntelliJ IDEA
- Maven

## 8. How to Run the Project

1. Clone or download this repository.
2. Open the project in IntelliJ IDEA.
3. Create the `VitalWatch` database in MySQL.
4. Execute the database table creation and sample data SQL scripts.
5. Configure the database connection properties in `settings.properties`.
6. Reload the Maven project.
7. Run `MainModule.java`.
8. Follow the console menu and dashboard output.

**Note:** Database credentials should be configured locally. Do not upload your actual `settings.properties` file to GitHub.

## 9. Unit Testing

JUnit 5 is used for unit testing.

The project contains 25 basic unit tests covering:

- Patient entity operations.
- Patient validation.
- HeartRateMonitor calculations.
- PulseOximeter calculations.
- Custom exception messages.

**Test Result: 25 tests passed.**

## 10. Key Features

- Real-time vital reading simulation.
- Early Warning Score calculation.
- Automated clinical alert generation.
- Concurrent nurse and physician notifications.
- Device disconnection detection.
- Concurrent ward risk calculation.
- Alert acknowledgement and resolution.
- MySQL database integration.

## 11. Conclusion

VitalWatch demonstrates how Java, MySQL, JDBC, multithreading, and asynchronous programming can be used to develop a patient monitoring application.

The system helps monitor patient vital signs, identify potential health risks, and support timely clinical responses through automated alerts.
