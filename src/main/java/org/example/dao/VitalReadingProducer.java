package org.example.dao;

import org.example.entity.VitalReading;

import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.function.Supplier;

public class VitalReadingProducer implements Runnable {

    private BlockingQueue<VitalReading> queue;
    private Supplier<VitalReading> readingSupplier;
    private int numberOfReadings;

    public VitalReadingProducer(
            BlockingQueue<VitalReading> queue,
            Supplier<VitalReading> readingSupplier,
            int numberOfReadings) {

        this.queue = Objects.requireNonNull(queue);
        this.readingSupplier = Objects.requireNonNull(readingSupplier);

        if (numberOfReadings <= 0) {
            throw new IllegalArgumentException(
                    "Number of readings must be positive.");
        }

        this.numberOfReadings = numberOfReadings;
    }

    @Override
    public void run() {

        try {
            for (int i = 0; i < numberOfReadings; i++) {

                VitalReading reading = readingSupplier.get();

                queue.put(reading);

                System.out.println(
                        "Reading added to queue: " + reading);

                Thread.sleep(2000);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Producer thread interrupted.");
        }
    }
}
