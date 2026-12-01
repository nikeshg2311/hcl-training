# Day 16 – Concurrency Essentials

## Objective

Understand Java concurrency, asynchronous programming, thread pools, Callable, Future and CompletableFuture through practical implementation.

## Concepts Covered

- Threads vs Executors
- ExecutorService and thread pools
- Runnable vs Callable
- Future and blocking get()
- CompletableFuture
- supplyAsync()
- thenApply()
- thenCombine()
- allOf()
- exceptionally()
- join()
- Asynchronous exception handling
- I/O-bound vs CPU-bound operations

## Daily Hands-on Task – Price Aggregator

Developed a Java application that retrieves prices from three simulated suppliers using different execution approaches.

### Implementation

- Sequential supplier price retrieval.
- Concurrent execution using ExecutorService, Callable and Future.
- Asynchronous execution using CompletableFuture.
- Combining supplier responses using thenCombine().
- Transforming results using thenApply().
- Waiting for asynchronous tasks using allOf().
- Handling supplier failures using exceptionally().
- Calculating and displaying the lowest available price.
- Comparing execution times using System.nanoTime().

### Performance Comparison

| Execution Approach | Execution Time | Lowest Price |
|---|---:|---:|
| Sequential | 4.56 seconds | Rs. 43500 |
| ExecutorService | 2.03 seconds | Rs. 43500 |
| CompletableFuture | 2.02 seconds | Rs. 43500 |
| Async Failure Handling | 2.01 seconds | Rs. 44000 |

CompletableFuture reduced execution time by approximately 55.70% compared with sequential execution.

### Failure Handling

Supplier B was intentionally made unavailable. The application handled the exception using exceptionally() and selected the lowest price from the remaining suppliers without crashing.

## Project Task – JFS-27 IT Helpdesk

Implemented an asynchronous agent availability checker using CompletableFuture.

### Files Created

- service/AgentAvailabilityService.java
- app/Day16FeatureTest.java

### Files Modified

- JFS27Menu.java

### Features Implemented

- Sequential agent availability checking.
- Concurrent agent availability checking.
- Independent availability checks using a fixed thread pool.
- Aggregation of asynchronous results using allOf().
- Exception handling using exceptionally().
- Exclusion of unavailable agents from automatic assignment.
- Preservation of round-robin rotation across assignments.
- Category-based assignment fallback.
- Prevention of automatic assignment when no agents are available.
- Dedicated console menu option for agent availability checking.
- Executor shutdown using finally blocks.

### Agent Availability Simulation

| Agent | Response Delay | Availability |
|---|---:|---|
| Agent1 | 1000 ms | Available |
| Agent2 | 2000 ms | Unavailable |
| Agent3 | 1500 ms | Available |

### Project Performance Comparison

| Execution Approach | Execution Time |
|---|---:|
| Sequential | 4.55 seconds |
| Asynchronous | 2.03 seconds |

- Time saved: 2.52 seconds
- Performance improvement: 55.38% reduction in execution time
- Speedup: Approximately 2.24 times

## Feature Testing

| Test Case | Result |
|---|---|
| Sequential availability result | PASS |
| Async availability result | PASS |
| Sequential and async results match | PASS |
| Unavailable agent excluded | PASS |
| Agent check failure handled | PASS |
| No available agents handled | PASS |
| Empty agent list handled | PASS |

Total tests: 7

Passed: 7

Failed: 0

## Integration Testing

- Independent availability checking returned Agent1 and Agent3.
- Round-robin assignment assigned Ticket 101 to Agent1.
- Subsequent round-robin assignment assigned Ticket 102 to Agent3.
- Category-based assignment selected Agent1 when Agent2 was unavailable.
- Console application exited successfully.

## Limitations

- Agent availability is simulated rather than retrieved from a live database or external API.
- Automatic assignment waits for all availability checks to complete.
- Manual reassignment retains its existing behavior.
- Availability checking failures are logged, and affected agents are excluded from automatic assignment.

## Learning Outcomes

- Understood how Java manages concurrent tasks using executors.
- Learned the difference between Callable and Runnable.
- Implemented asynchronous task execution using CompletableFuture.
- Combined and transformed asynchronous results.
- Handled asynchronous exceptions without terminating the application.
- Improved response time by executing independent operations concurrently.
- Integrated concurrency into an existing Java application without concurrent modification of shared ticket data.

## Conclusion

Successfully implemented Java concurrency concepts in both the standalone Price Aggregator application and the JFS-27 IT Helpdesk project. The asynchronous implementation demonstrated improved execution time and successful exception handling.