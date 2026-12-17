package org.example.dao;

import java.util.concurrent.CompletableFuture;

public class ClinicalAlertNotifier {

    public void sendCriticalAlert(int patientId, String message) {

        CompletableFuture<Void> nurseNotification =
                CompletableFuture.runAsync(() -> {
                    System.out.println(
                            "Critical alert sent to assigned nurse for Patient ID: "
                                    + patientId);
                    System.out.println("Nurse Message: " + message);
                });

        CompletableFuture<Void> doctorNotification =
                CompletableFuture.runAsync(() -> {
                    System.out.println(
                            "Critical alert sent to on-call physician for Patient ID: "
                                    + patientId);
                    System.out.println("Doctor Message: " + message);
                });

        CompletableFuture.allOf(
                nurseNotification, doctorNotification
        ).join();

        System.out.println("Both notifications completed.");
    }
}


