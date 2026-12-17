package org.example.main;

import org.example.dao.*;
import org.example.entity.Alert;
import org.example.entity.VitalReading;
import org.example.exception.PatientNotFoundException;

import java.util.*;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class MainModule {

    public static void main(String[] args) throws SQLException {

        System.out.println("Welcome to VitalWatch!");

        IVitalWatchService service = new VitalWatchServiceImpl();

        BlockingQueue<VitalReading> queue =
                new LinkedBlockingQueue<>();

        Map<Integer, LocalDateTime> lastReadingTime =
                new ConcurrentHashMap<>();

        Map<Integer, Integer> assignedNurses =
                new ConcurrentHashMap<>(
                        service.GetDeviceNurseMapping()
                );

        DisconnectSweep disconnectSweep =
                new DisconnectSweep(lastReadingTime, assignedNurses);

        ScheduledExecutorService scheduler =
                Executors.newScheduledThreadPool(1);

        ExecutorService producerExecutor =
                Executors.newVirtualThreadPerTaskExecutor();

        int numberOfDevices = 10;
        int readingsPerDevice = 5;

        Thread workerThread = Thread.ofVirtual().start(
                new VitalReadingWorker(
                        queue,
                        service,
                        numberOfDevices * readingsPerDevice
                )
        );

        scheduler.scheduleAtFixedRate(
                disconnectSweep,
                0,
                30,
                TimeUnit.SECONDS
        );

        for (int deviceId = 1;
             deviceId <= numberOfDevices;
             deviceId++) {

            int currentDeviceId = deviceId;

            lastReadingTime.put(
                    currentDeviceId,
                    LocalDateTime.now()
            );

            producerExecutor.submit(
                    new VitalReadingProducer(
                            queue,
                            () -> {

                                VitalReading reading =
                                        new VitalReading();

                                reading.setDeviceId(currentDeviceId);
                                reading.setVitalType("HeartRate");

                                double value =
                                        Math.random() < 0.1
                                                ? 120 + Math.random() * 30
                                                : 70 + Math.random() * 20;

                                reading.setReadingValue(value);

                                lastReadingTime.put(
                                        currentDeviceId,
                                        LocalDateTime.now()
                                );

                                return reading;
                            },
                            readingsPerDevice
                    )
            );
        }

        producerExecutor.shutdown();

        try {

            producerExecutor.awaitTermination(
                    2,
                    TimeUnit.MINUTES
            );

            workerThread.join();

            // Calculate readings processed per second

            int totalReadings =
                    VitalReadingWorker.getReadingsProcessed();

            double readingsPerSecond =
                    totalReadings / 10.0;

            System.out.println("\nDashboard");
            System.out.println("------------------------------");

            System.out.println(
                    "Total Readings Processed: " + totalReadings
            );

            System.out.println(
                    "Readings Processed Per Second: "
                            + readingsPerSecond
            );

            System.out.println("------------------------------");

            System.out.println(
                    "All vital readings processed successfully."
            );

// Calculate ward risk summaries concurrently

            WardRiskAggregator aggregator = new WardRiskAggregator();

            Map<Integer, Map<Integer, Double>> wardRiskResults =
                    aggregator.calculateWardRisk();

// Display ward risk summaries

            System.out.println("\nWard Risk Summary:");

            for (Map.Entry<Integer, Map<Integer, Double>> ward :
                    wardRiskResults.entrySet()) {

                System.out.println("Ward ID: " + ward.getKey());

                for (Map.Entry<Integer, Double> patient :
                        ward.getValue().entrySet()) {

                    System.out.println(
                            "Patient ID: " + patient.getKey()
                                    + ", Risk Score: " + patient.getValue()
                    );
                }
            }


// Display Five Most Recent Alerts

            List<Alert> recentAlerts = service.GetRecentAlerts();

            System.out.println("\nFive Most Recent Alerts:");
            System.out.println("------------------------------");

            for (Alert alert : recentAlerts) {

                System.out.println("Alert ID: " + alert.getAlertId());
                System.out.println("Patient ID: " + alert.getPatientId());
                System.out.println("Severity: " + alert.getSeverity());
                System.out.println("Status: " + alert.getStatus());

                if (alert.getStatus().equalsIgnoreCase("Open")) {

                    long elapsedMinutes = Duration.between(
                            alert.getTriggeredAt(),
                            LocalDateTime.now()
                    ).toMinutes();

                    System.out.println(
                            "Unacknowledged Time: "
                                    + elapsedMinutes + " minutes"
                    );
                }

                System.out.println("------------------------------");



            }

            alertManagementMenu(service);


        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Main thread interrupted.");

        } finally {

            scheduler.shutdown();
            producerExecutor.shutdownNow();
        }
    }

    public static void alertManagementMenu(IVitalWatchService service) {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== ALERT MANAGEMENT =====");
            System.out.println("1. Acknowledge Alert");
            System.out.println("2. Resolve Alert");
            System.out.println("3. Exit");

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {

                System.out.print("Enter Alert ID: ");
                int alertId = scanner.nextInt();

                System.out.print("Enter Nurse ID: ");
                int nurseId = scanner.nextInt();

                service.AcknowledgeAlert(
                        alertId,
                        nurseId,
                        LocalDateTime.now()
                );

            } else if (choice == 2) {

                System.out.print("Enter Alert ID: ");
                int alertId = scanner.nextInt();

                service.ResolveAlert(alertId);

            } else if (choice == 3) {

                System.out.println("Exiting Alert Management.");
                break;

            } else {

                System.out.println("Invalid choice. Try again.");
            }
        }
    }

}

