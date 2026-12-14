# Day 26 – Spring Boot Fundamentals

## 1. Training Overview

- Week: 5
- Sprint: 3
- Module: 6 – Spring Boot Fundamentals
- Project: JFS-27 IT Helpdesk and Service Desk Ticketing
- Java Version: 21
- Spring Boot Version: 4.2.0
- Spring Framework Version: 7.1.0
- Build Tool: Maven
- Embedded Server: Apache Tomcat 11.0.27

## 2. Learning Objectives

- Understand Spring Boot architecture and auto-configuration.
- Generate applications using Spring Initializr.
- Understand Spring Boot starters.
- Implement layered application architecture.
- Externalize application settings using YAML.
- Bind configuration using @ConfigurationProperties.
- Configure development, testing and production profiles.
- Implement conditional bean registration.
- Analyse the Conditions Evaluation Report.
- Understand Spring Boot DevTools and Actuator.
- Integrate Spring Boot into an existing multi-module Java project.

## 3. Spring Boot Concepts

| Concept | Description |
|---|---|
| Spring Initializr | Generates a Spring Boot project with required dependencies. |
| Starter | Groups related dependencies for a particular application requirement. |
| Auto-configuration | Automatically configures components based on dependencies and conditions. |
| Embedded Tomcat | Runs the web application without installing an external server. |
| Actuator | Provides application monitoring and health endpoints. |
| DevTools | Supports development-time features such as automatic restart. |
| Profiles | Enable environment-specific application configurations. |
| YAML | Provides structured externalized configuration. |
| Configuration Properties | Binds external configuration to Java objects. |
| Conditional Beans | Registers beans only when specified conditions are satisfied. |
| BOM | Manages compatible dependency versions. |

## 4. Daily Hands-on – SpringBootLab

A standalone Spring Boot application was created using Spring Initializr with Web MVC, Actuator, DevTools and Configuration Processor support.

### Application Architecture

Controller → Service → Configuration Properties

The application contains:

- SpringBootLabApplication.java
- HelpdeskProperties.java
- HelpdeskController.java
- HelpdeskService.java
- NotificationService.java

### Externalized Configuration

Three application settings were externalized using @ConfigurationProperties.

| Property | Default | Dev | Test | Prod |
|---|---|---|---|---|
| Application name | Helpdesk Default | Helpdesk Dev | Helpdesk Test | Helpdesk Production |
| Maximum tickets | 100 | 10 | 5 | 1000 |
| Notifications enabled | false | false | false | true |

The application runs on port 8080.

### REST Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/helpdesk/welcome | Returns a welcome message |
| GET | /api/helpdesk/config | Returns active configuration |
| GET | /api/helpdesk/notifications | Returns conditional bean availability |
| GET | /actuator/health | Returns application health |
| GET | /actuator/info | Exposes application information endpoint |

## 5. Conditional Bean Registration

NotificationService uses @ConditionalOnProperty to control bean registration based on the notifications-enabled property.

Development profile:

- Notifications enabled: false
- NotificationService bean: Not registered

Production profile:

- Notifications enabled: true
- NotificationService bean: Registered

Optional dependency injection allows the controller to operate even when the notification bean is unavailable.

This demonstrates conditional component registration without changing Java source code between environments.

## 6. Auto-configuration Report

The application was started with the --debug argument to inspect the Conditions Evaluation Report.

The report contains:

- Positive matches
- Negative matches
- Exclusions
- Unconditional configuration classes

Positive matches included Tomcat, Spring MVC, Actuator web endpoints and system metrics configuration.

Negative matches included unavailable optional libraries and NotificationService under the development profile.

The report demonstrated how Spring Boot evaluates configuration conditions and determines which components should be registered.

## 7. Running SpringBootLab

Navigate to the SpringBootLab directory.

Development profile:

    mvn spring-boot:run "-Dspring-boot.run.profiles=dev"

Testing profile:

    mvn spring-boot:run "-Dspring-boot.run.profiles=test"

Production profile:

    mvn spring-boot:run "-Dspring-boot.run.profiles=prod"

Auto-configuration report:

    mvn spring-boot:run "-Dspring-boot.run.profiles=dev" "-Dspring-boot.run.arguments=--debug"

Automated testing:

    mvn clean test

## 8. Project Integration – JFS-27 IT Helpdesk

Spring Boot was integrated into the existing ticket-service Maven module.

The existing parent POM and other Maven modules were preserved.

Spring Boot dependency management was introduced using the spring-boot-dependencies BOM.

### Existing Classes Registered as Spring Beans

- TicketService
- InMemoryRepository
- NotificationService
- RoundRobinAssignmentStrategy

The existing classes were registered using @Configuration and @Bean without rewriting their implementations.

### New Spring Boot Components

- TicketServiceApplication.java
- TicketBeanConfig.java
- TicketProperties.java
- TicketOverviewService.java
- TicketController.java

### Project Configuration

| Property | Default | Dev | Test | Prod |
|---|---|---|---|---|
| Maximum tickets | 100 | 50 | 10 | 10000 |
| SLA target hours | 24 | 2 | 1 | 24 |
| Notifications enabled | false | false | false | true |
| Server port | 8081 | 8081 | 8081 | 8081 |

Development and production configurations were validated through REST responses and automated tests.

### Project REST Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/tickets/welcome | Service welcome message |
| GET | /api/tickets/config | Active configuration |
| GET | /api/tickets/summary | Ticket analytics summary |
| GET | /actuator/health | Application health |
| GET | /actuator/info | Application information endpoint |

### Running the Project

Execute from the JFS-27 parent directory.

Development profile:

    mvn -pl ticket-service spring-boot:run "-Dspring-boot.run.profiles=dev"

Production profile:

    mvn -pl ticket-service spring-boot:run "-Dspring-boot.run.profiles=prod"

Automated testing:

    mvn -pl ticket-service -am clean test

Complete reactor build:

    mvn clean package

## 9. Automated Validation

### SpringBootLab

| Test Class | Passed | Failed |
|---|---|---|
| SpringBootLabApplicationTests | 5 | 0 |
| DevProfileTests | 5 | 0 |
| ProdProfileTests | 5 | 0 |
| TestProfileTests | 5 | 0 |
| Total | 20 | 0 |

### JFS-27 Spring Boot Validation

| Test Class | Passed | Failed |
|---|---|---|
| TicketServiceDevTests | 8 | 0 |
| TicketServiceProdTests | 5 | 0 |
| Total | 13 | 0 |

### Existing Core Java Regression Validation

| Validation | Passed | Failed |
|---|---|---|
| Day 15 Feature Test | 18 | 0 |
| Day 16 Feature Test | 7 | 0 |
| Day 17 Feature Test | 16 | 0 |
| Total | 41 | 0 |

### Overall Validation Summary

- SpringBootLab tests: 20
- Project Spring Boot tests: 13
- Core Java regression checks: 41
- Total successful checks: 74
- Failed checks: 0

The regression programs were executed separately from Maven to verify existing Core Java functionality.

## 10. Final Maven Reactor Build

| Component | Result |
|---|---|
| JFS-27 IT Helpdesk | SUCCESS |
| Auth Service | SUCCESS |
| Ticket Service | SUCCESS |
| Knowledge Base Service | SUCCESS |
| Report Service | SUCCESS |

Final build status: BUILD SUCCESS

The ticket-service module successfully generated its standard Maven JAR.

## 11. Technical Evidence

The evidence directory contains screenshots covering application startup, externalized configuration, profile switching, conditional beans, auto-configuration, automated testing, project integration, regression validation and the final reactor build.

## 12. Current Scope and Limitations

- The project currently uses in-memory ticket storage.
- MySQL and CSV data loading are not connected to the Spring-managed TicketService.
- The generic repository bean is registered but is not yet used by the existing TicketService.
- The existing TicketService creates its own notification object.
- The project notification setting does not yet control actual notification behaviour.
- Ticket capacity and SLA configuration values are illustrative settings and are not enforced by the existing business logic.
- Only read-only REST endpoints are exposed.
- Authentication, authorization and concurrent write handling are not implemented.
- The project test profile is configured but has not been separately validated.
- Executable Spring Boot JAR repackaging is not configured for ticket-service.
- The production profile is a local training configuration, not a production deployment.

## 13. Learning Outcomes

Successfully understood Spring Boot fundamentals, auto-configuration, starters, externalized configuration, profile management, conditional beans, dependency injection and application monitoring.

Integrated Spring Boot into the existing JFS-27 Ticket Service while preserving previous Core Java implementations.

All 74 planned automated tests and regression checks passed successfully.

## 14. Conclusion

Day 26 established the foundation for transforming the existing Core Java IT Helpdesk application into a Spring Boot-based service architecture. The implementation provides a working REST service skeleton that can be extended with database integration, business APIs, security and additional microservices in subsequent training modules.