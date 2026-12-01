# Day 15 – Optional and Date/Time API

## Objective

Understand Java Optional, eliminate unsafe null returns, and implement modern date and time operations using the java.time API.

## Concepts Covered

- Optional.of(), ofNullable() and empty()
- map() and flatMap()
- orElse(), orElseGet() and orElseThrow()
- isPresent(), isEmpty() and ifPresentOrElse()
- Custom exception handling
- Objects.requireNonNull()
- LocalDate and LocalDateTime
- ZonedDateTime
- Duration and Period
- DateTimeFormatter
- ChronoUnit
- IST and UTC time zone conversion

## Daily Hands-on Task – Subscription Calculator

Implemented SubscriptionCalculator.java to perform:

- Subscription expiry date calculation
- Remaining subscription days calculation
- Grace period calculation
- Active, grace period and expired subscription identification
- Optional-based subscription lookup
- Custom SubscriptionNotFoundException
- Duration and period calculations
- IST and UTC time zone conversion
- Formatted date and time display

## Project Integration – JFS-27 IT Helpdesk

### Optional-Based Ticket Lookup

- Implemented findTicketById() returning Optional<Ticket>.
- Implemented requireTicket() using orElseThrow() with TicketNotFoundException.
- Removed the previous getTicketById() method.
- Updated existing callers across the project.

### Pending Ticket Queue

- Refactored processNextPendingTicket() to return Optional<Ticket>.
- Used ifPresentOrElse() to handle empty and non-empty queues.
- Eliminated explicit null returns from pending ticket processing.

### Date and Time Management

- Retained java.time for entity timestamps, SLA deadlines and ticket closure timestamps.
- Refactored getClosedAt() to return Optional<LocalDateTime>.
- Implemented clearClosedAt() to reset closure timestamps.
- Preserved the three-day ticket reopening rule.
- Verified that no legacy java.util.Date usage was found in the source search.

### Model Improvements

- Improved null handling in Ticket, User and SupportGroup models.
- Used Objects.requireNonNull() for mandatory getter values.
- Used Optional.orElse() for optional text information.
- Preserved existing model getter return types where appropriate.

### Assignment Strategy Improvements

- Added validation for null, empty and blank agent names.
- Improved round-robin index handling when the available agent list changes.
- Preserved category-based and round-robin assignment functionality.

## Functional Testing

Created Day15FeatureTest.java to verify the implemented features.

| Test Category | Passed |
|---|---:|
| Optional lookup and exception handling | 3/3 |
| Nullable model fields | 3/3 |
| Pending ticket queue | 2/2 |
| Ticket closure and reopening | 4/4 |
| SLA tracking | 1/1 |
| Assignment strategies | 5/5 |
| Total | 18/18 |

### Test Results

- Passed: 18
- Failed: 0
- Total: 18
- Result: ALL TESTS PASSED

The existing Day 14 analytics report also executed successfully.

## Maven Build

All five Maven reactor modules built successfully:

- JFS-27 IT Helpdesk
- Auth Service
- Ticket Service
- Knowledge Base Service
- Report Service

## Deliverables

- SubscriptionCalculator.java
- Day15FeatureTest.java
- Updated project models, services and assignment strategies
- Execution evidence
- README.md

## Learning Outcomes

- Understood how Optional represents missing values safely.
- Learned when to use Optional, default values and mandatory value validation.
- Implemented custom exceptions using orElseThrow().
- Applied modern Java date and time APIs.
- Improved null handling while preserving existing project functionality.
- Verified implemented features through standalone functional testing.

## Git Commit

day-15: optional-date-time