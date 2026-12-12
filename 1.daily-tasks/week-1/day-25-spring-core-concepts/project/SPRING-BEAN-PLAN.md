# JFS-27 – Spring Bean Architecture Plan

## 1. Project Overview

- Project ID: JFS-27
- Project Title: IT Helpdesk & Service Desk Ticketing System
- Domain: IT Operations
- Training Day: 25
- Module: Spring Core Concepts
- Database: jfs27_it_helpdesk

The objective of this document is to identify the Spring-managed components required for the IT Helpdesk application and define their responsibilities, bean scopes and dependency injection relationships.

This document represents a proposed architecture for future Spring integration.

## 2. Existing Project Modules

| Module | Responsibility |
|---|---|
| auth-service | Authentication, user management and authorization |
| ticket-service | Ticket creation, assignment, status management and SLA tracking |
| kb-service | Knowledge base article management |
| report-service | Agent performance, SLA compliance and analytical reports |

## 3. Spring Bean Design Principles

The following principles will be followed during Spring integration:

- Use constructor dependency injection exclusively.
- Declare required dependencies using private final fields.
- Use interfaces where interchangeable implementations are required.
- Use @Service for business logic components.
- Use @Repository for data access components.
- Use @Component for supporting utilities and strategies.
- Use @Configuration and @Bean for explicit bean registration.
- Use @Primary and @Qualifier to resolve multiple eligible implementations.
- Prefer singleton scope for stateless services and repositories.
- Use prototype scope only when independent mutable instances are required.
- Avoid storing request-specific mutable data inside singleton services.
- Avoid circular dependencies between components.

## 4. Proposed Service Beans

| Bean | Annotation | Scope | Responsibility |
|---|---|---|---|
| AuthService | @Service | Singleton | Authenticate users |
| UserService | @Service | Singleton | Manage user information and roles |
| TicketService | @Service | Singleton | Create and manage tickets |
| AssignmentService | @Service | Singleton | Assign and reassign tickets |
| SlaService | @Service | Singleton | Calculate SLA deadlines and track breaches |
| CommentService | @Service | Singleton | Manage ticket comments and internal notes |
| NotificationService | @Service | Singleton | Coordinate ticket notifications |
| KnowledgeBaseService | @Service | Singleton | Manage knowledge base articles |
| ReportService | @Service | Singleton | Generate operational reports |
| CsatService | @Service | Singleton | Manage customer satisfaction feedback |

These services will contain business logic and delegate database operations to repositories.

## 5. Proposed Repository Beans

| Repository | Associated Database Table |
|---|---|
| UserRepository | app_user |
| CategoryRepository | category |
| SupportGroupRepository | support_group |
| SupportGroupMemberRepository | support_group_member |
| SlaPolicyRepository | sla_policy |
| TicketRepository | ticket |
| AssignmentRepository | assignment |
| CommentRepository | comment |
| SlaEventRepository | sla_event |
| KnowledgeBaseRepository | kb_article |
| TicketKnowledgeBaseRepository | ticket_kb_article |
| CsatRepository | csat |

Repository implementations will be managed using @Repository or future Spring Data repository registration.

The repositories will be responsible for storing, retrieving and updating database records.

The proposed repository names correspond to the existing relational database entities.

## 6. Strategy Beans

### 6.1 Notification Strategy

Interface: NotificationSender

Proposed implementations:

- EmailSender
- SmsSender

EmailSender will be configured as the preferred implementation using @Primary.

SmsSender will be selected explicitly using @Qualifier("smsSender") where required.

This approach allows notification channels to be extended without modifying the core notification contract.

### 6.2 Ticket Assignment Strategy

Interface: AssignmentStrategy

Proposed implementations:

- LeastWorkloadAssignmentStrategy
- RoundRobinAssignmentStrategy

LeastWorkloadAssignmentStrategy is proposed as the default strategy.

The strategy will consider eligible agents belonging to the appropriate support group.

RoundRobinAssignmentStrategy may be selected explicitly when required.

The assignment algorithm and concurrency controls will be implemented and validated in subsequent training sessions.

### 6.3 SLA Calculation Strategy

Interface: SlaCalculationStrategy

Proposed implementations:

- BusinessHoursSlaStrategy
- CalendarHoursSlaStrategy

BusinessHoursSlaStrategy is proposed as the default implementation to support the project requirement that SLA calculations exclude non-working hours.

CalendarHoursSlaStrategy may be used for policies that explicitly require continuous elapsed-time calculations.

Business-hour calendars, holidays and working schedules must be defined before production implementation.

## 7. Constructor Dependency Injection Plan

| Service | Proposed Constructor Dependencies |
|---|---|
| AuthService | UserRepository, PasswordHasher |
| UserService | UserRepository |
| TicketService | TicketRepository, CategoryRepository, AssignmentService, SlaService, NotificationService |
| AssignmentService | AssignmentRepository, TicketRepository, SupportGroupMemberRepository, AssignmentStrategy |
| SlaService | SlaPolicyRepository, SlaEventRepository, SlaCalculationStrategy |
| CommentService | CommentRepository, TicketRepository |
| NotificationService | NotificationSender implementations, NotificationFormatter |
| KnowledgeBaseService | KnowledgeBaseRepository, TicketKnowledgeBaseRepository |
| ReportService | ReportRepository |
| CsatService | CsatRepository, TicketRepository |

The dependencies will be supplied through constructors rather than field injection or setter injection.

For independently deployed modules, dependencies crossing service boundaries will be accessed through appropriate service clients or APIs instead of directly injecting remote service objects.

## 8. Explicit Bean Configuration

The following supporting objects are candidates for explicit registration using @Configuration and @Bean:

| Bean | Purpose |
|---|---|
| NotificationFormatter | Format ticket notification messages |
| Clock | Provide a configurable time source for SLA calculations |
| PasswordHasher | Provide secure password hashing through a suitable implementation |
| BusinessHoursCalendar | Provide working-day and working-hour configuration |

These beans will be configured according to the requirements of their respective service modules.

## 9. Bean Scope Planning

### Singleton Scope

Singleton scope will be used for stateless services, repository implementations, formatters and stateless strategies.

Spring maintains one singleton instance per bean definition within each application context.

Singleton components must avoid unsafe shared mutable state.

### Prototype Scope

Prototype scope may be used for independent mutable report-generation contexts or other temporary processing objects when justified.

Spring creates a new prototype instance each time the bean is requested.

If a singleton service requires a fresh prototype instance for each operation, an appropriate provider mechanism will be used.

Prototype destruction callbacks are not automatically managed by Spring.

## 10. Bean Lifecycle Planning

The following lifecycle annotations may be used where resource management is necessary:

- @PostConstruct: Validate configuration and initialize resources after dependency injection.
- @PreDestroy: Release application-owned resources during normal container shutdown.

Possible use cases include initialization and cleanup of notification clients or other external integrations.

Framework-managed resources will follow their respective lifecycle management mechanisms.

## 11. Proposed Ticket Creation Workflow

1. Receive and validate the ticket creation request.
2. Identify the requester and applicable ticket category.
3. Create the ticket using TicketService.
4. Determine the eligible support group and agent.
5. Apply the configured assignment strategy.
6. Calculate SLA deadlines using the applicable SLA policy.
7. Persist related ticket, assignment and SLA records.
8. Complete the database transaction.
9. Trigger the appropriate notification after successful persistence.

Related database operations must be protected by suitable transaction boundaries.

External notification failures must be handled without incorrectly reporting that an already committed ticket was not created.

## 12. Project Requirements Mapping

| Functional Requirement | Proposed Components |
|---|---|
| FR1 – Create ticket and attach screenshot | TicketService, TicketRepository, future AttachmentService |
| FR2 – Automatically assign agent | AssignmentService, AssignmentStrategy |
| FR3 – Update ticket status, priority and notes | TicketService, CommentService |
| FR4 – Track SLA and flag breaches | SlaService, SlaCalculationStrategy |
| FR5 – Reassign tickets | AssignmentService, AssignmentRepository |
| FR6 – Link knowledge base articles | KnowledgeBaseService, TicketKnowledgeBaseRepository |
| FR7 – Reopen tickets within three days | TicketService, Clock |
| FR8 – View agent performance metrics | ReportService, ReportRepository |

## 13. Non-Functional Requirement Considerations

- Internal comments must not be exposed to unauthorized requesters.
- Ticket retrieval must support pagination and efficient database queries.
- SLA calculations must account for configured business hours.
- Attachments must be validated against permitted file types and size limits.
- Singleton services must be designed for safe concurrent use.
- Authentication credentials must be handled securely.

These requirements will require additional implementation and testing during future Spring training modules.

## 14. Current Implementation Status

The standalone NotificationLab application demonstrates:

- Spring IoC container and ApplicationContext.
- Constructor dependency injection.
- Component scanning.
- @Component, @Service and @Repository.
- @Configuration and @Bean.
- @Primary and @Qualifier.
- Singleton and prototype bean scopes.
- @PostConstruct and @PreDestroy.
- Ten successful automated validation checks.

The NotificationLab uses simulated notifications and an in-memory repository.

The existing JFS-27 project source code and MySQL schema have not been modified as part of Day 25.

The service beans, repositories and strategies described in this document are proposed components for future Spring integration, not claims of completed production implementation.

## 15. Conclusion

The proposed Spring architecture separates business logic, data access and interchangeable strategies into clearly defined components.

Constructor dependency injection will reduce tight coupling and improve maintainability and testability.

This architecture provides a foundation for migrating the existing JFS-27 Core Java application toward a Spring-based Java Full Stack application.