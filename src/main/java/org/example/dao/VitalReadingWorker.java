package org.example.dao;

import org.example.entity.VitalReading;
import org.example.exception.PatientNotFoundException;
import org.example.exception.DeviceOfflineException;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class VitalReadingWorker implements Runnable {

    private BlockingQueue<VitalReading> queue;
    private IVitalWatchService vitalWatchService;
    private int numberOfReadings;

    private static AtomicInteger readingsProcessed =
            new AtomicInteger(0);

    public VitalReadingWorker(
            BlockingQueue<VitalReading> queue,
            IVitalWatchService vitalWatchService,
            int numberOfReadings) {

        this.queue = queue;
        this.vitalWatchService = vitalWatchService;
        this.numberOfReadings = numberOfReadings;
    }

    @Override
    public void run() {

        Map<Integer, Integer> devicePatientMap =
                vitalWatchService.GetDevicePatientMapping();

        try {
            for (int i = 0; i < numberOfReadings; i++) {

                VitalReading reading = queue.take();

                long startTime = System.nanoTime();

                vitalWatchService.RecordVitalReading(
                        reading.getDeviceId(),
                        reading.getVitalType(),
                        reading.getReadingValue(),
                        reading.getRecordedAt()
                );

                readingsProcessed.incrementAndGet();

                Integer patientId =
                        devicePatientMap.get(reading.getDeviceId());

                if (patientId != null) {

                    double score =
                            vitalWatchService.ComputeEarlyWarningScore(patientId);

                    if (score >= 30) {

                        vitalWatchService.RaiseClinicalAlert(
                                patientId,
                                score
                        );

                        long endTime = System.nanoTime();

                        double elapsedMilliseconds =
                                (endTime - startTime) / 1_000_000.0;

                        System.out.println(
                                "Reading-to-alert processing time: "
                                        + elapsedMilliseconds + " milliseconds"
                        );
                    }
                }

                System.out.println(
                        "Worker saved reading: " + reading
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Worker thread interrupted.");

        } catch (PatientNotFoundException | DeviceOfflineException e) {

            System.out.println(
                    "Unable to process vital reading: " + e.getMessage()
            );
        }
    }

    public static int getReadingsProcessed() {
        return readingsProcessed.get();
    }
}
