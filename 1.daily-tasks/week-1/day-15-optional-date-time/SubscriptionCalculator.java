
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

// Custom exception
class SubscriptionNotFoundException extends RuntimeException {

    public SubscriptionNotFoundException(String message) {
        super(message);
    }
}

// Subscription model
class Subscription {

    private int id;
    private String customer;
    private LocalDate startDate;
    private int durationMonths;
    private int graceDays;

    public Subscription(int id, String customer,
                        LocalDate startDate,
                        int durationMonths, int graceDays) {

        this.id = id;
        this.customer = customer;
        this.startDate = startDate;
        this.durationMonths = durationMonths;
        this.graceDays = graceDays;
    }

    public int getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpiryDate() {
        return startDate.plusMonths(durationMonths);
    }

    public LocalDate getGraceEndDate() {
        return getExpiryDate().plusDays(graceDays);
    }

    public long getRemainingDays() {
        return Math.max(0, ChronoUnit.DAYS.between(
                LocalDate.now(), getExpiryDate()));
    }

    public String getStatus() {

        LocalDate today = LocalDate.now();

        if (today.isBefore(startDate)) {
            return "NOT STARTED";
        }

        if (today.isBefore(getExpiryDate())) {
            return "ACTIVE";
        }

        if (today.isBefore(getGraceEndDate())) {
            return "GRACE PERIOD";
        }

        return "EXPIRED";
    }
}

// Subscription lookup service
class SubscriptionService {

    private final Map<Integer, Subscription> subscriptions =
            new HashMap<>();

    public void addSubscription(Subscription subscription) {
        subscriptions.put(subscription.getId(), subscription);
    }

    public Optional<Subscription> findById(int id) {
        return Optional.ofNullable(subscriptions.get(id));
    }

    public Subscription getSubscription(int id) {

        return findById(id).orElseThrow(
                () -> new SubscriptionNotFoundException(
                        "Subscription not found: " + id));
    }
}

// Main application
public class SubscriptionCalculator {

    public static void main(String[] args) {

        SubscriptionService service = new SubscriptionService();

        LocalDate today = LocalDate.now();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy");

        // Create sample subscriptions
        service.addSubscription(new Subscription(
                101, "Customer1", today, 1, 7));

        service.addSubscription(new Subscription(
                102, "Customer2",
                today.minusMonths(1).minusDays(2), 1, 7));

        service.addSubscription(new Subscription(
                103, "Customer3",
                today.minusMonths(2), 1, 7));

        System.out.println("===== SUBSCRIPTION CALCULATOR =====");

        // 1. Subscription details
        for (int id = 101; id <= 103; id++) {

            Subscription subscription =
                    service.getSubscription(id);

            System.out.println("\nSubscription ID: "
                    + subscription.getId());

            System.out.println("Customer: "
                    + subscription.getCustomer());

            System.out.println("Start Date: "
                    + subscription.getStartDate().format(formatter));

            System.out.println("Expiry Date: "
                    + subscription.getExpiryDate().format(formatter));

            System.out.println("Grace Period Ends: "
                    + subscription.getGraceEndDate().format(formatter));

            System.out.println("Remaining Days: "
                    + subscription.getRemainingDays());

            System.out.println("Status: "
                    + subscription.getStatus());
        }

        // 2. Optional.of()
        System.out.println("\n===== OPTIONAL OPERATIONS =====");

        Optional<String> plan = Optional.of("Premium");

        System.out.println("Plan: " + plan.orElse("Basic"));

        // 3. Optional.map() and orElse()
        String customer = service.findById(101)
                .map(Subscription::getCustomer)
                .orElse("Unknown Customer");

        System.out.println("Customer Lookup: " + customer);

        // 4. Optional.orElseGet()
        String missingCustomer = service.findById(999)
                .map(Subscription::getCustomer)
                .orElseGet(() -> "Customer Not Found");

        System.out.println("Missing Customer: " + missingCustomer);

        // 5. Optional.flatMap()
        Optional<Integer> subscriptionId = Optional.of(101);

        String subscriptionStatus = subscriptionId
                .flatMap(service::findById)
                .map(Subscription::getStatus)
                .orElse("NOT FOUND");

        System.out.println("Subscription Status: "
                + subscriptionStatus);

        // 6. Optional.empty()
        Optional<String> coupon = Optional.empty();

        System.out.println("Coupon: "
                + coupon.orElse("No Coupon Available"));

        // 7. Custom exception handling
        System.out.println("\n===== EXCEPTION HANDLING =====");

        try {
            service.getSubscription(999);
        } catch (SubscriptionNotFoundException e) {
            System.out.println(e.getMessage());
        }

        // 8. Period calculation
        System.out.println("\n===== PERIOD CALCULATION =====");

        Subscription subscription = service.getSubscription(101);

        Period period = Period.between(
                subscription.getStartDate(),
                subscription.getExpiryDate());

        System.out.println("Subscription Duration: "
                + period.getMonths() + " month(s)");

        // 9. Duration calculation
        System.out.println("\n===== DURATION CALCULATION =====");

        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusHours(24);

        Duration duration = Duration.between(start, end);

        System.out.println("Duration in Hours: "
                + duration.toHours());

        System.out.println("Duration in Minutes: "
                + duration.toMinutes());

        // 10. IST and UTC conversion
        System.out.println("\n===== TIME ZONE CONVERSION =====");

        ZonedDateTime ist = ZonedDateTime.now(
                ZoneId.of("Asia/Kolkata"));

        ZonedDateTime utc = ist.withZoneSameInstant(
                ZoneId.of("UTC"));

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern(
                        "dd-MM-yyyy HH:mm:ss z");

        System.out.println("IST Time: "
                + ist.format(timeFormatter));

        System.out.println("UTC Time: "
                + utc.format(timeFormatter));

        System.out.println("\n===== PROGRAM COMPLETED =====");
    }
}
