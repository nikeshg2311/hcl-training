# Day 25 – Spring Core Concepts

## 1. Training Overview

| Parameter | Details |
|---|---|
| Week | 5 |
| Sprint | 3 |
| Module | 6 |
| Day | 25 |
| Topic | Spring Core Concepts |
| Daily Hands-on | NotificationLab |
| Project | JFS-27 – IT Helpdesk & Service Desk Ticketing System |

## 2. Objective

The objective of this session is to understand the fundamentals of the Spring Framework, including Inversion of Control, Dependency Injection, Spring bean management, bean scopes, lifecycle callbacks and annotation-based configuration.

The NotificationLab application demonstrates these concepts through a notification system supporting Email and SMS implementations.

## 3. Technologies Used

| Technology | Version / Details |
|---|---|
| Java | 21 |
| Spring Framework | 6.2.11 |
| Jakarta Annotation API | 2.1.1 |
| Maven Compiler Plugin | 3.13.0 |
| Exec Maven Plugin | 3.5.0 |
| Build Tool | Apache Maven |
| IDE | Visual Studio Code |
| Version Control | Git and GitHub |

The application uses the Spring Framework directly without Spring Boot to demonstrate the core container and bean management concepts.

## 4. Concepts Covered

| Concept | Description |
|---|---|
| Inversion of Control | Transfers object creation and management responsibility to the Spring container |
| Dependency Injection | Supplies required dependencies to an object |
| ApplicationContext | Provides access to Spring-managed beans |
| Spring Bean | An object managed by the Spring container |
| Constructor Injection | Supplies dependencies through a class constructor |
| Component Scanning | Discovers annotated classes automatically |
| Singleton Scope | Returns the same bean instance within an application context |
| Prototype Scope | Creates a new instance for each bean request |
| Bean Lifecycle | Manages bean initialization and destruction |

## 5. Spring Annotations Implemented

| Annotation | Implementation |
|---|---|
| @Component | EmailSender, SmsSender, SingletonBean, PrototypeBean and LifecycleBean |
| @Service | NotificationService |
| @Repository | NotificationRepository |
| @Configuration | AppConfig |
| @ComponentScan | Discovers components in the application package |
| @Bean | Registers NotificationFormatter |
| @Primary | Selects EmailSender as the preferred implementation |
| @Qualifier | Explicitly selects SmsSender |
| @Scope | Configures singleton and prototype beans |
| @PostConstruct | Executes initialization after dependency injection |
| @PreDestroy | Executes cleanup during normal singleton bean destruction |

## 6. Application Structure

```text
day-25-spring-core-concepts/
├── NotificationLab/
│   ├── pom.xml
│   └── src/main/java/com/hcl/notificationlab/
│       ├── AppConfig.java
│       ├── NotificationSender.java
│       ├── EmailSender.java
│       ├── SmsSender.java
│       ├── NotificationService.java
│       ├── NotificationFormatter.java
│       ├── NotificationRepository.java
│       ├── SingletonBean.java
│       ├── PrototypeBean.java
│       ├── LifecycleBean.java
│       ├── NotificationLabApp.java
│       └── NotificationLabValidation.java
├── project/
│   └── SPRING-BEAN-PLAN.md
├── evidence/
└── README.md
```

## 7. Component Responsibilities

| Component | Responsibility |
|---|---|
| NotificationSender | Defines the notification contract |
| EmailSender | Simulates email notification delivery |
| SmsSender | Simulates SMS notification delivery |
| NotificationService | Coordinates formatting, notification delivery and storage |
| NotificationFormatter | Adds the JFS-27 project prefix |
| NotificationRepository | Stores notification history in memory |
| AppConfig | Configures the Spring application context |
| SingletonBean | Demonstrates singleton scope |
| PrototypeBean | Demonstrates prototype scope |
| LifecycleBean | Demonstrates initialization and destruction callbacks |
| NotificationLabApp | Executes the Spring Core demonstrations |
| NotificationLabValidation | Performs automated application validation |

## 8. Constructor Dependency Injection

NotificationService receives four dependencies through its constructor:

- Default NotificationSender
- SMS NotificationSender
- NotificationFormatter
- NotificationRepository

All required dependencies are declared as private final fields.

No field injection or setter injection is used.

Since NotificationService contains a single constructor, an explicit @Autowired annotation is not required.

### Dependency Selection

EmailSender is annotated with @Primary, making it the preferred implementation for an unqualified NotificationSender dependency.

The SMS dependency is selected explicitly using @Qualifier("smsSender").

This resolves ambiguity when multiple beans implement the same interface.

## 9. Bean Configuration and Repository

NotificationFormatter is registered explicitly using a @Bean method inside AppConfig.

NotificationRepository is registered through @Repository and maintains an in-memory list of notification messages.

The application successfully formats, displays and stores two notifications.

The repository returns a copy of the notification history to avoid exposing its internal list directly.

## 10. Bean Scope Demonstration

### Singleton Scope

Two requests for SingletonBean returned the same object.

Observed output:

```text
Singleton Object 1: 104966
Singleton Object 2: 104966
Same object: true
```

### Prototype Scope

Two requests for PrototypeBean created different objects.

Observed output:

```text
Prototype Object 1: 1137285401
Prototype Object 2: 949815359
Same object: false
```

System.identityHashCode() was used to display object identity hash codes.

Reference equality using the == operator was used to verify whether the returned objects were identical.

Identity hash codes may vary between executions and are not guaranteed unique memory addresses.

## 11. Bean Lifecycle Demonstration

The LifecycleBean demonstrates the following stages:

1. Constructor execution.
2. Initialization using @PostConstruct.
3. Business method execution.
4. Spring container closure.
5. Cleanup using @PreDestroy.

Observed lifecycle output:

```text
[Lifecycle] Constructor called
[Lifecycle] @PostConstruct called
[Lifecycle] Bean initialized

[Lifecycle] Bean is performing its task

Closing Spring container...
[Lifecycle] @PreDestroy called
[Lifecycle] Resources released

Spring container closed.
```

Spring automatically invokes destruction callbacks for managed singleton beans during normal container closure.

Prototype bean destruction callbacks are not automatically managed by Spring.

## 12. Application Output

```text
--- @Primary Demonstration ---
Email notification: [JFS-27 IT Helpdesk] Your helpdesk ticket has been created.
[Repository] Notification saved

--- @Qualifier Demonstration ---
SMS notification: [JFS-27 IT Helpdesk] Your helpdesk ticket has been resolved.
[Repository] Notification saved

--- @Bean and @Repository Demonstration ---
Notification History:
[JFS-27 IT Helpdesk] Your helpdesk ticket has been created.
[JFS-27 IT Helpdesk] Your helpdesk ticket has been resolved.
Total notifications stored: 2
```

## 13. Automated Validation

A standalone Java validation class was implemented to verify Spring bean availability, dependency selection, notification formatting, repository operations and bean scopes.

| Test | Result |
|---|---|
| NotificationService bean available | PASS |
| @Primary selects EmailSender | PASS |
| Named bean selects SmsSender | PASS |
| @Bean formatter works correctly | PASS |
| Repository initially empty | PASS |
| Two notifications stored | PASS |
| Notification content is correct | PASS |
| Singleton returns same instance | PASS |
| Prototype returns different instances | PASS |
| Lifecycle bean available | PASS |

Final validation output:

```text
===== FINAL VALIDATION SUMMARY =====
Total tests : 10
Passed      : 10
Failed      : 0
Final result: PASS

BUILD SUCCESS
```

The actual @Qualifier constructor behavior and lifecycle callback execution were additionally verified through console output.

The automated validation checks lifecycle bean availability but does not independently assert every lifecycle callback.

## 14. Build and Execution Instructions

Navigate to the NotificationLab directory.

### Compile the application

```powershell
mvn clean compile
```

### Run the application

```powershell
mvn compile exec:java
```

### Run automated validation

```powershell
mvn compile exec:java "-Dexec.mainClass=com.hcl.notificationlab.NotificationLabValidation"
```

The Maven configuration uses the exec.mainClass property to support switching between the main application and validation class.

The default main class is NotificationLabApp.

## 15. Issue Encountered and Resolution

During the initial validation execution, Maven executed NotificationLabApp instead of NotificationLabValidation because the main class was explicitly configured in the Maven plugin.

The issue was resolved by replacing the hardcoded main class configuration with the configurable exec.mainClass property.

After the correction, NotificationLabValidation executed successfully and all ten validation checks passed.

## 16. Own Project – JFS-27 Spring Bean Planning

The project-specific task involves planning Spring integration for the existing IT Helpdesk application.

The proposed architecture includes:

- Service beans for business logic.
- Repository beans corresponding to existing database entities.
- Notification strategies.
- Ticket assignment strategies.
- SLA calculation strategies.
- Constructor dependency injection relationships.
- Explicit bean configuration.
- Bean scope and lifecycle management.
- Functional and non-functional requirement mapping.

The planning document is available at:

[Spring Bean Architecture Plan](project/SPRING-BEAN-PLAN.md)

The existing project source code and MySQL database have not been modified during this session.

## 17. Technical Evidence

| Screenshot | Description |
|---|---|
| [01 – Constructor Injection](evidence/01-constructor-injection-primary-qualifier.png) | Constructor injection, @Primary and @Qualifier |
| [02 – Bean Scopes](evidence/02-singleton-prototype-scopes.png) | Singleton and prototype identity verification |
| [03 – Bean Lifecycle](evidence/03-bean-lifecycle-demonstration.png) | Initialization and destruction callbacks |
| [04 – Bean and Repository](evidence/04-bean-and-repository-demonstration.png) | Explicit bean registration and notification storage |
| [05 – Final Validation](evidence/05-notification-lab-final-validation.png) | Ten successful automated validation checks |

## 18. Learning Outcomes

- Understood Inversion of Control and Dependency Injection.
- Created and managed beans using the Spring container.
- Implemented constructor injection exclusively.
- Resolved dependency ambiguity using @Primary and @Qualifier.
- Understood annotation-based and explicit bean registration.
- Demonstrated singleton and prototype scopes.
- Implemented bean lifecycle callbacks.
- Created a layered notification application.
- Validated application behavior using automated checks.
- Planned Spring integration for the JFS-27 project.

## 19. Implementation Limitations

NotificationLab is an educational demonstration of Spring Core concepts.

Email and SMS notifications are simulated through console output.

NotificationRepository uses temporary in-memory storage rather than MySQL.

Lifecycle initialization and cleanup are simulated using log messages.

The application is designed for a standalone sequential demonstration and has not been tested for concurrent access.

The proposed JFS-27 Spring architecture will be implemented during subsequent training sessions.

## 20. Completion Checklist

- [x] Maven-based Spring application created.
- [x] NotificationSender interface implemented.
- [x] Email and SMS implementations created.
- [x] Constructor dependency injection implemented.
- [x] @Primary and @Qualifier demonstrated.
- [x] Spring bean annotations demonstrated.
- [x] Singleton and prototype scopes verified.
- [x] Bean lifecycle callbacks demonstrated.
- [x] All ten automated validation checks passed.
- [x] JFS-27 Spring bean architecture planned.

## 21. Git Commit

`day-25: spring-core-concepts`

## 22. Conclusion

The NotificationLab application successfully demonstrates the fundamental concepts of the Spring Framework.

Constructor dependency injection, bean configuration, dependency selection, bean scopes and lifecycle management were implemented and validated.

The proposed JFS-27 Spring bean architecture establishes a foundation for future Spring-based development of the IT Helpdesk application.