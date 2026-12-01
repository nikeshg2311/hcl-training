package app;

import service.AgentAvailabilityService;
import java.util.List;

public class Day16FeatureTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(
            String testName, boolean condition) {

        if (condition) {

            passed++;
            System.out.println("[PASS] " + testName);

        } else {

            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }

    public static void main(String[] args) {

        System.out.println(
                "===== DAY 16 FEATURE TEST =====");

        AgentAvailabilityService service =
                new AgentAvailabilityService();

        List<String> agents =
                List.of("Agent1", "Agent2", "Agent3");

        // Test sequential execution
        List<String> sequentialResult =
                service.checkAgentsSequentially(agents);

        check("Sequential availability result",
                sequentialResult.equals(
                        List.of("Agent1", "Agent3")));

        // Test asynchronous execution
        List<String> asyncResult =
                service.checkAgentsAsync(agents);

        check("Async availability result",
                asyncResult.equals(
                        List.of("Agent1", "Agent3")));

        check("Sequential and async results match",
                sequentialResult.equals(asyncResult));

        check("Unavailable agent excluded",
                !asyncResult.contains("Agent2"));

        // Test failure handling
        List<String> failureResult =
                service.checkAgentsAsync(
                        List.of("Agent1", "UnknownAgent", "Agent3"));

        check("Agent check failure handled",
                failureResult.equals(
                        List.of("Agent1", "Agent3")));

        // Test no available agents
        List<String> unavailableResult =
                service.checkAgentsAsync(
                        List.of("Agent2"));

        check("No available agents handled",
                unavailableResult.isEmpty());

        // Test empty input
        List<String> emptyResult =
                service.checkAgentsAsync(List.of());

        check("Empty agent list handled",
                emptyResult.isEmpty());

        System.out.println("\n===== TEST SUMMARY =====");

        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Day 16 tests failed.");
        }

        System.out.println("All Day 16 tests passed.");
    }
}