# Day 17 – Java 9–21 Features, Immutable Collections and Modern APIs

## Objective

To understand and implement modern Java features introduced between Java 9 and Java 21 through a Shape and Invoice Lab.

## Environment

- Java: OpenJDK 21.0.12.1
- Maven: Apache Maven 3.10.0
- IDE: Visual Studio Code
- Operating System: Windows 11
- Version Control: Git and GitHub

## Concepts Implemented

| Feature | Java Version | Implementation |
|---|---|---|
| Immutable collection factories | Java 9 | List.of(), Set.of(), Map.of() |
| Local variable type inference | Java 10 | var |
| Modern String methods | Java 11 | strip(), isBlank(), lines(), repeat() |
| Switch expressions | Java 14 | Area calculation |
| Text blocks | Java 15 | Invoice email template |
| Records | Java 16 | Circle, Rectangle, Triangle, Invoice |
| Pattern matching for instanceof | Java 16 | Shape identification |
| Sealed interfaces | Java 17 | Shape interface |
| Pattern matching for switch | Java 21 | Exhaustive shape area calculation |

## Implementation Details

### 1. Records and Compact Constructors

Created Circle, Rectangle, Triangle and Invoice records. Compact constructors validate numerical inputs and reject invalid dimensions.

### 2. Sealed Interfaces and Pattern Matching

Created a sealed Shape interface permitting Circle, Rectangle and Triangle implementations.

Used an exhaustive pattern-matching switch expression to calculate the area of each shape without explicit casting.

### 3. Invoice Email Template

Implemented a multiline invoice email using Java text blocks and the formatted() method.

The Invoice record calculates the total amount using quantity and unit price.

### 4. Immutable Collections

Demonstrated List.of(), Set.of() and Map.of().

Attempted to modify an unmodifiable list and successfully handled UnsupportedOperationException.

Created a mutable ArrayList copy to demonstrate supported modifications.

### 5. Modern String Methods

Used Scanner to accept customer input.

- strip(): Removes leading and trailing whitespace.
- isBlank(): Detects empty or whitespace-only input.
- lines(): Processes multiline strings.
- repeat(): Generates repeated characters.

### 6. Local Variable Type Inference

Demonstrated var with strings, integers, doubles, records and collections.

## Compilation and Execution

Compile:

`javac --release 21 ModernJavaLab.java`

Run:

`java ModernJavaLab`

## Test Results

| Test Case | Expected Result | Status |
|---|---|---|
| Circle area | 78.54 | PASS |
| Rectangle area | 40.00 | PASS |
| Triangle area | 12.00 | PASS |
| Negative radius | Exception handled | PASS |
| Record equality | true | PASS |
| Invoice total | INR 1500.00 | PASS |
| Immutable list modification | UnsupportedOperationException | PASS |
| Mutable copy modification | Monitor added | PASS |
| Valid customer input | Whitespace removed | PASS |
| Blank customer input | Input rejected | PASS |
| Multiline processing | Three departments | PASS |
| Local variable inference | Successful execution | PASS |

## Learning Outcomes

- Reduced boilerplate code using records.
- Validated record components using compact constructors.
- Restricted interface implementations using sealed interfaces.
- Implemented exhaustive pattern-matching switch expressions.
- Generated readable multiline templates using text blocks.
- Understood mutable and unmodifiable collections.
- Processed and validated user input using modern String APIs.
- Understood compile-time local variable type inference.

## Evidence

Execution screenshots are maintained in the evidence directory.

## Conclusion

The Modern Java Lab successfully demonstrates modern Java language features and collection APIs using Java 21. All demonstrated functional test cases passed.

---

## Project Implementation – JFS-27 IT Helpdesk

### Objective

Refactor the existing IT Helpdesk application using modern Java features while preserving existing functional requirements and backward compatibility.

### 1. Modern Switch Expressions

Refactored traditional switch statements into modern switch expressions.

**Modified files:**

- `service/TicketService.java`
- `service/AgentAvailabilityService.java`

**Implementation:**

- Simplified ticket priority ranking.
- Simplified agent availability delay selection.
- Eliminated unnecessary break statements.
- Preserved existing assignment and concurrency behaviour.

### 2. Type-Safe Ticket Status

Created `model/TicketStatus.java` to replace String-based internal ticket status representation with an enum.

**Supported statuses:**

- OPEN
- IN_PROGRESS
- RESOLVED
- CLOSED

**Features:**

- Case-insensitive status conversion.
- Whitespace removal using strip().
- Empty input validation using isBlank().
- Invalid status rejection.
- Status descriptions using switch expressions.
- Completed ticket identification.

The existing String-based getter and setter interfaces were retained for backward compatibility with the menu, CSV loader and existing test classes.

### 3. Agent Metrics Record

Created `model/AgentMetrics.java` using Java records.

**Record components:**

- agentName
- resolvedTickets
- slaBreaches

**Features:**

- Immutable metric values.
- Automatically generated accessors.
- Automatically generated equals(), hashCode() and toString().
- Compact constructor validation.
- Rejection of blank agent names and negative metric values.

Integrated the record into TicketService for agent performance reporting.

### 4. Notification Service Using Text Blocks

Created `service/NotificationService.java` to generate formatted ticket status notifications.

The notification contains:

- Employee name
- Ticket ID
- Ticket title
- Priority
- Current status
- Status description

Notifications are generated during ticket status updates, closure and reopening.

The notification is displayed in the console. External email delivery is not implemented.

### 5. Ticket Update Refactoring

Refactored ticket update operations to:

- Validate status before modifying ticket details.
- Centralize status transition logic.
- Maintain closure timestamps.
- Clear closure timestamps when reopening tickets.
- Generate notifications after updating ticket details.
- Prevent invalid status input from changing the ticket's status or priority.

### Project Files

| File | Change |
|---|---|
| Ticket.java | Enum-based internal status |
| TicketStatus.java | New status enum |
| AgentMetrics.java | New immutable record |
| TicketService.java | Modern Java integration |
| AgentAvailabilityService.java | Switch expression |
| NotificationService.java | Text block notifications |
| Day17FeatureTest.java | Feature validation |

### Build Verification

Build command:

    mvn clean verify

Result: BUILD SUCCESS

All five Maven reactor components built successfully.

- JFS-27 IT Helpdesk
- auth-service
- ticket-service
- kb-service
- report-service

### Automated Feature and Regression Testing

| Test Suite | Passed | Failed |
|---|---:|---:|
| Day 17 Feature Test | 16 | 0 |
| Day 15 Regression Test | 18 | 0 |
| Day 16 Regression Test | 7 | 0 |
| Total | 41 | 0 |

The feature test classes were executed directly using Java after Maven compilation.

### Additional Integration Testing

| Test | Result |
|---|---|
| Day 11 regression verification | Passed |
| CSV user loading | Passed |
| CSV ticket loading | Passed |
| Menu ticket status update | Passed |
| Lowercase status conversion | Passed |
| Whitespace handling | Passed |
| Agent metrics reporting | Passed |
| Ticket closure | Passed |
| Ticket reopening | Passed |
| Notification generation | Passed |
| Invalid status rejection | Passed |
| Final ticket state verification | Passed |

### Concurrency Regression Results

| Execution Type | Time |
|---|---:|
| Sequential | 4.57 seconds |
| Asynchronous | 2.02 seconds |

- Execution time reduction: 55.8%
- Speedup: Approximately 2.26 times
- Available agents: Agent1 and Agent3

These measurements were obtained using simulated agent availability checks.

### Technical Evidence

The evidence directory contains 29 screenshots covering:

- Standalone modern Java demonstrations
- Baseline Maven build and feature tests
- Incremental project refactoring
- Final Maven build
- Feature and regression testing
- CSV integration testing
- Menu integration testing
- Invalid input validation
- Final ticket state verification

### Learning Outcomes

- Applied records to immutable data models.
- Implemented type-safe status management using enums.
- Used modern switch expressions to simplify decision-making.
- Implemented formatted notifications using text blocks.
- Maintained backward compatibility during refactoring.
- Understood the importance of regression and integration testing.
- Validated existing functionality after introducing modern Java features.

### Definition of Done

- [x] Records implemented meaningfully.
- [x] Sealed interface implemented in the standalone lab.
- [x] Modern switch expressions implemented.
- [x] Pattern matching demonstrated.
- [x] Immutable collections demonstrated.
- [x] Modern String APIs demonstrated.
- [x] Text block notifications integrated.
- [x] Maven build successful.
- [x] All 41 automated project checks passed.
- [x] CSV and menu integration verified.
- [x] Technical evidence collected.

### Conclusion

The Day 17 standalone lab and JFS-27 IT Helpdesk refactoring successfully demonstrate modern Java features. The application uses more type-safe, readable and maintainable code while preserving the tested existing functionality.