# Day 14 – Streams API

## Objective

Understand Java Streams API, functional data processing, Collectors, and sequential versus parallel stream execution.

## Concepts Covered

- Stream creation
- Intermediate and terminal operations
- Lambda expressions and method references
- filter(), map(), sorted(), distinct() and limit()
- Collectors.groupingBy()
- Collectors.partitioningBy()
- Collectors.summingDouble()
- Collectors.averagingInt()
- Collectors.counting()
- Collectors.joining()
- Collectors.summarizingDouble()
- Sequential and parallel streams
- Avoiding external mutation inside streams

## Daily Hands-on – Sales Analytics

Developed SalesAnalytics.java to process 1,000 sample orders using Java Streams API.

### Features Implemented

- Revenue calculation by product category
- Top three customers based on completed purchase revenue
- Partitioning completed and non-completed orders
- Average basket size calculation
- Comma-separated unique product list
- Order count by status
- Revenue summary statistics
- Sequential and parallel stream performance comparison

### Execution Results

| Metric | Result |
|---|---|
| Total Orders | 1000 |
| Completed Orders | 323 |
| Pending Orders | 366 |
| Cancelled Orders | 311 |
| Total Revenue | Rs. 10,194,100 |
| Average Basket Size | 2.98 |
| Sequential Execution | 41.3317 ms |
| Parallel Execution | 15.3375 ms |
| Speedup | 2.69x |

Both sequential and parallel streams produced the same displayed computational result. Execution times may vary depending on hardware and JVM conditions.

## Project Integration – JFS-27 IT Helpdesk

Refactored existing agent performance reports and implemented additional analytics using Java Streams and Collectors.

### Files Modified

- TicketService.java
- JFS27Menu.java

### Methods Implemented or Refactored

- getResolvedTicketCount()
- getSlaBreachCount()
- getTicketsByStatus()
- getTicketsByPriority()
- getTicketsByAgent()
- getSlaBreachReport()
- printHelpdeskReport()

### Project Enhancements

- Refactored FR8 agent performance metrics using Collectors.counting().
- Implemented ticket grouping by status, priority and assigned agent.
- Implemented SLA classification using Collectors.partitioningBy().
- Added a consolidated Helpdesk Analytics report.
- Integrated the analytics report into console menu option 11.
- Updated the exit option to 12.
- Avoided external mutation inside stream operations.
- Preserved existing SLA deadline calculation logic.

## Build and Validation

- Successfully compiled all five Maven modules.
- Successfully executed the console application.
- Verified ticket status, priority and agent grouping.
- Verified analytics menu integration.
- Verified successful application exit.

## Key Learnings

- Streams simplify collection processing and reduce boilerplate code.
- Collectors provide efficient grouping, aggregation and partitioning.
- Intermediate stream operations are lazy.
- Terminal operations trigger stream processing.
- Parallel streams can improve CPU-intensive workloads but are not always faster.
- Stateless stream operations improve maintainability and reduce concurrency-related risks.

## Technologies Used

- Java 21
- Java Streams API
- Java Collections Framework
- Apache Maven
- Git and GitHub

## Git Commit

`day-14: streams-api`