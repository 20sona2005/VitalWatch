package org.example.dao;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

public class DisconnectSweep implements Runnable {

    private Map<Integer, LocalDateTime> lastReadingTime;
    private Map<Integer, Integer> assignedNurses;
    private Set<Integer> disconnectedDevices;

    public DisconnectSweep(
            Map<Integer, LocalDateTime> lastReadingTime,
            Map<Integer, Integer> assignedNurses) {

        this.lastReadingTime = lastReadingTime;
        this.assignedNurses = assignedNurses;
        this.disconnectedDevices = ConcurrentHashMap.newKeySet();
    }

    @Override
    public void run() {

        LocalDateTime currentTime = LocalDateTime.now();

        for (Map.Entry<Integer, LocalDateTime> entry :
                lastReadingTime.entrySet()) {

            int deviceId = entry.getKey();
            LocalDateTime lastReading = entry.getValue();

            if (lastReading != null &&
                    lastReading.isBefore(currentTime.minusMinutes(5))) {

                if (disconnectedDevices.add(deviceId)) {

                    Integer nurseId = assignedNurses.get(deviceId);

                    System.out.println(
                            "Device " + deviceId + " is disconnected.");

                    if (nurseId != null) {
                        System.out.println(
                                "Notification sent to Nurse ID: " + nurseId);
                    }
                }
            }
        }
    }

    public Set<Integer> getDisconnectedDevices() {
        return new HashSet<>(disconnectedDevices);
    }
}


