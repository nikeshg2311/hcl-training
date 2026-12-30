# Assignment 10 - SOLID and Design Patterns

A parcel booking costs INR 50 with flat pricing or INR 30 per started kilogram with weight-based pricing. For the same 1,500 g parcel the two strategies return INR 50 and INR 60.

## Submission

- [Before and after class diagrams](assignment-10-submission/class-diagrams.md)
- [Original example and design rationale](assignment-10-submission/design-rationale.md)
- [Java source](src/main/java/com/hcl/shipping)
- [Executable examples and tests](src/test/java/com/hcl/shipping/BookingServiceTest.java)

## Run the examples

Use Java 21 and Maven from the repository root.

```powershell
mvn -f assignments/assignment-10/pom.xml test
```

The five tests cover switching strategies, rounding at a kilogram boundary, rejecting invalid input, handling a failed save and reading a saved booking back from H2. The test creates the database table in memory and captures confirmation emails locally. No external database or email account is needed.
