package app;

import model.Ticket;
import service.TicketService;
import exception.TicketNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.Arrays;

import strategy.CategoryAssignmentStrategy;
import strategy.RoundRobinAssignmentStrategy;

public class Day15FeatureTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String test, boolean result) {
        if (result) {
            System.out.println("[PASS] " + test);
            passed++;
        } else {
            System.out.println("[FAIL] " + test);
            failed++;
        }
    }

    public static void main(String[] args) {

        TicketService service = new TicketService();

        Ticket ticket = new Ticket(
                501L,
                "Laptop issue",
                "Laptop not starting",
                "Hardware",
                "HIGH",
                "OPEN",
                "Employee1",
                null
        );

        service.createTicket(ticket);

        System.out.println("\n===== DAY 15 FEATURE TEST =====");

        // TEST 1: Existing ticket lookup
        Optional<Ticket> found = service.findTicketById(501L);

        check("Existing ticket lookup", found.isPresent());

        // TEST 2: Missing ticket lookup
        check("Missing ticket returns empty Optional",
                service.findTicketById(999L).isEmpty());

        // TEST 3: Custom exception
        try {
            service.requireTicket(999L);
            check("Custom exception handling", false);
        } catch (TicketNotFoundException e) {
            check("Custom exception handling", true);
            System.out.println(e.getMessage());
        }

        // TEST 4: Missing notes
        check("Missing notes return empty string",
                ticket.getNotes().isEmpty());

        // TEST 5: Unassigned ticket
        check("Missing assigned agent returns empty string",
                ticket.getAssignedTo().isEmpty());

        // TEST 6: Open ticket closure timestamp
        check("Open ticket has no closure timestamp",
                ticket.getClosedAt().isEmpty());

        // TEST 7: Pending ticket queue
        service.enqueueTicket(501L);

        check("Pending queue returns ticket",
                service.processNextPendingTicket().isPresent());

        // TEST 8: Empty pending queue
        check("Empty queue returns empty Optional",
                service.processNextPendingTicket().isEmpty());

        // TEST 9: Close ticket
        service.updateTicketStatus(501L, "CLOSED");

        check("Closed ticket contains closure timestamp",
                ticket.getClosedAt().isPresent());

        // TEST 10: Reopen within three days
        service.reopenTicket(501L);

        check("Ticket reopened successfully",
                "OPEN".equals(ticket.getStatus()));

        // TEST 11: Closure timestamp cleared
        check("Reopened ticket has no closure timestamp",
                ticket.getClosedAt().isEmpty());

        // TEST 12: Expired reopening window
        service.updateTicketStatus(501L, "CLOSED");

        ticket.setClosedAt(
                LocalDateTime.now().minusDays(4));

        try {
            service.reopenTicket(501L);
            check("Expired reopening window rejected", false);
        } catch (IllegalStateException e) {
            check("Expired reopening window rejected", true);
            System.out.println(e.getMessage());
        }

        // TEST 13: SLA deadline
        service.setSlaDeadline(501L, 24);

        check("SLA deadline is not breached",
                !service.isSlaBreached(501L));

        // TEST 14: Category assignment
        CategoryAssignmentStrategy categoryStrategy =
                new CategoryAssignmentStrategy(
                        Map.of("Hardware", "Agent1"));

        check("Category assignment works",
                "Agent1".equals(categoryStrategy.assignTicket(
                        ticket, List.of("Agent1", "Agent2"))));

        // TEST 15: Round-robin assignment
        RoundRobinAssignmentStrategy roundRobin =
                new RoundRobinAssignmentStrategy();

        check("Round-robin first assignment",
                "Agent1".equals(roundRobin.assignTicket(
                        ticket, List.of("Agent1", "Agent2"))));

        // TEST 16: Reduced agent list
        check("Round-robin handles reduced agent list",
                "Agent1".equals(roundRobin.assignTicket(
                        ticket, List.of("Agent1"))));

        // TEST 17: Null agent validation
        try {
            categoryStrategy.assignTicket(
                    ticket, Arrays.asList("Agent1", null));

            check("Null agent rejected", false);

        } catch (IllegalArgumentException e) {
            check("Null agent rejected", true);
        }

        // TEST 18: Blank agent validation
        try {
            roundRobin.assignTicket(
                    ticket, List.of("Agent1", " "));

            check("Blank agent rejected", false);

        } catch (IllegalArgumentException e) {
            check("Blank agent rejected", true);
        }

        // Existing Day 14 analytics
        System.out.println("\n===== ANALYTICS VERIFICATION =====");

        service.printHelpdeskReport();

        // Final test summary
        System.out.println("\n===== TEST SUMMARY =====");

        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed == 0) {
            System.out.println("ALL TESTS PASSED");
        } else {
            throw new AssertionError("Some tests failed.");
        }
    }
}