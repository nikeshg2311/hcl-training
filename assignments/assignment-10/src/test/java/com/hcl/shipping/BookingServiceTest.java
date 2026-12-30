package com.hcl.shipping;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

class BookingServiceTest {
    private static final String EMAIL = "buyer@example.com";

    @Test
    void sameBookingWorksWithEitherStrategy() {
        var events = new ArrayList<String>();
        ShipmentRepository repository = (shipment, fee) -> events.add("saved " + fee);
        ConfirmationEmail email = (to, fee) -> events.add("sent " + to + " " + fee);

        assertEquals(50, new BookingService(new FlatRate(), repository, email).book(EMAIL, 1500));
        assertEquals(60, new BookingService(new WeightBasedRate(), repository, email).book(EMAIL, 1500));
        assertEquals(List.of("saved 50", "sent buyer@example.com 50",
                             "saved 60", "sent buyer@example.com 60"), events);
    }

    @Test
    void chargesForEachStartedKilogram() {
        var rate = new WeightBasedRate();
        assertEquals(30, rate.feeInRupees(new Shipment(EMAIL, 1)));
        assertEquals(30, rate.feeInRupees(new Shipment(EMAIL, 1000)));
        assertEquals(60, rate.feeInRupees(new Shipment(EMAIL, 1001)));
    }

    @Test
    void invalidBookingsStopBeforeAnySideEffects() {
        var service = new BookingService(new FlatRate(),
                (shipment, fee) -> fail("Unexpected save"),
                (to, fee) -> fail("Unexpected confirmation"));
        assertThrows(IllegalArgumentException.class, () -> service.book("bad address", 1));
        assertThrows(IllegalArgumentException.class, () -> service.book(null, 1));
        assertThrows(IllegalArgumentException.class, () -> service.book(EMAIL, 0));
        assertThrows(IllegalArgumentException.class, () -> service.book(EMAIL, -1));
    }

    @Test
    void failedSavePreventsConfirmation() {
        var service = new BookingService(new FlatRate(),
                (shipment, fee) -> { throw new IllegalStateException("Database offline"); },
                (to, fee) -> fail("Unexpected confirmation"));
        assertThrows(IllegalStateException.class, () -> service.book(EMAIL, 500));
    }

    @Test
    void storesBookingAndQueuesMatchingEmailLocally() throws Exception {
        var db = new JdbcDataSource();
        db.setURL("jdbc:h2:mem:booking");
        var outbox = new ArrayList<String>();
        try (var connection = db.getConnection(); var sql = connection.createStatement()) {
            sql.execute("CREATE TABLE shipments (email VARCHAR, grams INT, fee_rupees INT)");
            var service = new BookingService(new WeightBasedRate(), new JdbcShipmentRepository(db),
                    (to, fee) -> outbox.add(to + " - Booking confirmed for INR " + fee));
            service.book(EMAIL, 2200);
            try (var rows = sql.executeQuery("SELECT email, grams, fee_rupees FROM shipments")) {
                assertTrue(rows.next());
                assertEquals(EMAIL, rows.getString("email"));
                assertEquals(2200, rows.getInt("grams"));
                assertEquals(90, rows.getInt("fee_rupees"));
                assertFalse(rows.next());
            }
            assertEquals(List.of("buyer@example.com - Booking confirmed for INR 90"), outbox);
        }
    }
}
