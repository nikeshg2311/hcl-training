# Design rationale

## Single Responsibility Principle

The starting point is an illustrative legacy class. This sketch shows the work done by its private methods.

```java
class LegacyBookingService {
    int book(String email, int grams) {
        validate(email, grams);
        int fee = 50;
        insertShipment(email, grams, fee);
        sendEmail(email, fee);
        return fee;
    }

    private void validate(String email, int grams) {
        if (email == null || !email.contains("@") || grams <= 0) {
            throw new IllegalArgumentException("Invalid shipment");
        }
    }

    private void insertShipment(String email, int grams, int fee) {
        jdbc.update("INSERT INTO shipments (email, grams, fee_rupees) VALUES (?, ?, ?)",
                    email, grams, fee);
    }

    private void sendEmail(String email, int fee) {
        mail.send(email, "Booking confirmed for INR " + fee);
    }
}
```

The sketch omits client setup. A change to email validation, a database column rename or a new mail provider each forces an edit to the same class. Splitting the work into private methods still leaves those independent reasons to change together.

In the [refactored source](../src/main/java/com/hcl/shipping), Shipment checks the email format and positive weight when created. JdbcShipmentRepository owns the SQL. ConfirmationEmail defines the delivery operation. BookingService owns the sequence of steps and sends confirmation only after a successful save. A delivery failure after that point would leave the booking saved. Reliable retries would require additional delivery tracking.

## Strategy and constructor injection

BookingService receives a ShippingStrategy, ShipmentRepository and ConfirmationEmail through its constructor. The caller chooses the implementations. Both pricing strategies accept the same validated shipment and return whole rupees.

```java
var standard = new BookingService(new FlatRate(), repository, confirmation);
var byWeight = new BookingService(new WeightBasedRate(), repository, confirmation);
```

FlatRate returns INR 50. WeightBasedRate rounds grams up to whole kilograms and charges INR 30 each. A 1,000 g parcel costs INR 30 by weight, while 1,001 g costs INR 60. A new pricing algorithm can implement ShippingStrategy without changing BookingService. This supports the Open/Closed Principle. Depending on the interfaces also lets tests replace the database and mail provider independently, illustrating Dependency Inversion.

## When each pattern fits

| Pattern | Example use case |
| --- | --- |
| Factory | If several entry points accept a tariff code, centralize the mapping from that code to a configured ShippingStrategy. |
| Adapter | Wrap a mail provider that expects a vendor-specific message object so it can accept ConfirmationEmail.send calls. |
| Repository | The implemented JdbcShipmentRepository hides the shipments table and JDBC statements behind save. |
| Builder | If bookings gain optional insurance, pickup windows and delivery instructions, use named builder methods to assemble those options. |

## Cost of unnecessary patterns

A builder for the current two required fields would duplicate the Shipment constructor and add another place to maintain validation. A factory for a single call site would make readers follow an extra method to discover the chosen rate. Keeping those choices direct makes the example easier to trace. Strategy already earns its place because two pricing rules exist and the same workflow uses both.
