
package com.mycompany.multiclienttasksimulator;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientTask implements Runnable {

    private final int clientId;
    private final Set<Integer> activeClients;
    private final AtomicInteger completedClients;

    public ClientTask(
            int clientId,
            Set<Integer> activeClients,
            AtomicInteger completedClients) {

        this.clientId = clientId;
        this.activeClients = activeClients;
        this.completedClients = completedClients;
    }

    @Override
    public void run() {

        String workerName = Thread.currentThread().getName();

        // Register this client as active
        activeClients.add(clientId);

        System.out.println(
                workerName + " | Client " + clientId + " | STARTED"
        );

        try {
            // Simulate client work
            int processingTime = 1000 + (clientId % 5) * 500;

            Thread.sleep(processingTime);

            System.out.println(
                    workerName + " | Client " + clientId + " | PROCESSING COMPLETED"
            );

            // Thread-safe increment
            int totalCompleted = completedClients.incrementAndGet();

            System.out.println(
                    workerName + " | Client " + clientId
                    + " | COMPLETED | Total completed: " + totalCompleted
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    workerName + " | Client " + clientId + " | INTERRUPTED"
            );

        } finally {

            // Always remove client from active collection
            activeClients.remove(clientId);
        }
    }
}
