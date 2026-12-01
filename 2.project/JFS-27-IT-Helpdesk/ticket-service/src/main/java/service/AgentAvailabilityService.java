package service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AgentAvailabilityService {

    // Simulate an external agent availability check
    public boolean checkAvailability(String agent) {

        System.out.println("Checking availability of " + agent);

        long delay;

        switch (agent) {

            case "Agent1":
                delay = 1000;
                break;

            case "Agent2":
                delay = 2000;
                break;

            case "Agent3":
                delay = 1500;
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown agent: " + agent);
        }

        try {

            Thread.sleep(delay);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Availability check interrupted", e);
        }

        // Simulate Agent2 being unavailable
        boolean available = !agent.equals("Agent2");

        System.out.println(agent + ": "
                + (available ? "AVAILABLE" : "UNAVAILABLE"));

        return available;
    }

    // Sequential availability checking
    public List<String> checkAgentsSequentially(
            List<String> agents) {

        System.out.println(
                "\n===== SEQUENTIAL AVAILABILITY CHECK =====");

        long startTime = System.nanoTime();

        List<String> availableAgents = new ArrayList<>();

        for (String agent : agents) {

            try {

                if (checkAvailability(agent)) {
                    availableAgents.add(agent);
                }

            } catch (RuntimeException e) {

                System.out.println(
                        "Unable to check " + agent
                                + ": " + e.getMessage());

                if (Thread.currentThread().isInterrupted()) {
                    throw e;
                }
            }
        }

        printResults(availableAgents, startTime);

        return availableAgents;
    }

    // Asynchronous availability checking
    public List<String> checkAgentsAsync(
            List<String> agents) {

        System.out.println(
                "\n===== ASYNC AVAILABILITY CHECK =====");

        long startTime = System.nanoTime();

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            List<CompletableFuture<Boolean>> futures =
                    new ArrayList<>();

            // Submit all availability checks
            for (String agent : agents) {

                CompletableFuture<Boolean> future =
                        CompletableFuture.supplyAsync(
                                () -> checkAvailability(agent),
                                executor)
                        .exceptionally(ex -> {

                            System.out.println(
                                    "Unable to check " + agent
                                            + ": " + ex.getMessage());

                            return false;
                        });

                futures.add(future);
            }

            // Wait for all availability checks
            CompletableFuture.allOf(
                    futures.toArray(
                            new CompletableFuture<?>[0])
            ).join();

            // Collect available agents
            List<String> availableAgents =
                    new ArrayList<>();

            for (int i = 0; i < agents.size(); i++) {

                if (futures.get(i).join()) {

                    availableAgents.add(agents.get(i));
                }
            }

            printResults(availableAgents, startTime);

            return availableAgents;

        } finally {

            executor.shutdown();
        }
    }

    // Print availability results and execution time
    private void printResults(
            List<String> availableAgents, long startTime) {

        long endTime = System.nanoTime();

        double executionTime =
                (endTime - startTime) / 1_000_000_000.0;

        System.out.println(
                "\nAvailable Agents: " + availableAgents);

        System.out.printf(
                "Execution Time: %.2f seconds%n",
                executionTime);
    }
}