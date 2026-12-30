# Shipment booking class diagrams

## Before

```mermaid
classDiagram
    class LegacyBookingService {
        +book(email, grams) int
        -validate(email, grams)
        -insertShipment(email, grams, fee)
        -sendEmail(email, fee)
    }
    LegacyBookingService --> DataSource : writes SQL
    LegacyBookingService --> MailClient : formats and sends
```

## After

```mermaid
classDiagram
    class BookingService {
        +BookingService(ShippingStrategy, ShipmentRepository, ConfirmationEmail)
        +book(email, grams) int
    }
    class Shipment {
        +String email
        +int grams
    }
    class ShippingStrategy {
        <<interface>>
        +feeInRupees(Shipment) int
    }
    class ShipmentRepository {
        <<interface>>
        +save(Shipment, fee)
    }
    class ConfirmationEmail {
        <<interface>>
        +send(recipient, fee)
    }
    BookingService ..> Shipment : creates
    BookingService --> ShippingStrategy : calculates fee
    BookingService --> ShipmentRepository : saves
    BookingService --> ConfirmationEmail : confirms
    ShippingStrategy <|.. FlatRate
    ShippingStrategy <|.. WeightBasedRate
    ShipmentRepository <|.. JdbcShipmentRepository
    JdbcShipmentRepository --> DataSource
    ConfirmationEmail <|.. TestOutbox : lambda
```

Solid arrows show dependencies. Dashed arrows with hollow triangles show interface implementations. TestOutbox represents the lambda that adds a message to a local list in the database test.
