
package com.mycompany.multiclienttasksimulator;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class MultiClientTaskSimulator {

    public static void main(String[] args) {

        final int TOTAL_CLIENTS = 20;
        final int THREAD_POOL_SIZE = 5;

        // Thread-safe collection for active clients
        Set<Integer> activeClients =
                ConcurrentHashMap.newKeySet();

        // Thread-safe counter
        AtomicInteger completedClients = new AtomicInteger(0);

        // Create a fixed thread pool
        ExecutorService executor =
                Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        System.out.println("======================================");
        System.out.println(" JAVA MULTI-CLIENT TASK SIMULATOR");
        System.out.println("======================================");
        System.out.println("Total Clients: " + TOTAL_CLIENTS);
        System.out.println("Thread Pool Size: " + THREAD_POOL_SIZE);
        System.out.println("--------------------------------------");

        // Submit 20 client tasks
        for (int i = 1; i <= TOTAL_CLIENTS; i++) {

            ClientTask task = new ClientTask(
                    i,
                    activeClients,
                    completedClients
            );

            executor.submit(task);
        }

        // No more tasks will be submitted
        executor.shutdown();

        try {

            // Wait for submitted tasks to finish
            boolean finished = executor.awaitTermination(
                    2, TimeUnit.MINUTES
            );

            if (!finished) {

                System.out.println(
                        "Time limit reached. Stopping remaining tasks..."
                );

                executor.shutdownNow();

                // Wait briefly for interrupted tasks to stop
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    System.out.println("Some tasks did not terminate.");
                }
            }

        } catch (InterruptedException e) {

            System.out.println("Main thread was interrupted.");

            executor.shutdownNow();

            Thread.currentThread().interrupt();
        }

        // Final report
        System.out.println();
        System.out.println("======================================");
        System.out.println(" FINAL SIMULATION REPORT");
        System.out.println("======================================");

        System.out.println(
                "Completed Clients: " + completedClients.get()
        );

        System.out.println(
                "Active Clients: " + activeClients.size()
        );

        System.out.println(
                "Active Client IDs: " + activeClients
        );

        System.out.println("Simulation Finished.");
    }
}
