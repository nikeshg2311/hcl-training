import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.Scanner;


// Sealed interface
sealed interface Shape
        permits Circle, Rectangle, Triangle {
}

// Circle record
record Circle(double radius) implements Shape {

    public Circle {
        if (!Double.isFinite(radius) || radius <= 0) {
            throw new IllegalArgumentException(
                    "Radius must be finite and positive");
        }
    }
}

// Rectangle record
record Rectangle(double length, double width)
        implements Shape {

    public Rectangle {
        if (!Double.isFinite(length)
                || !Double.isFinite(width)
                || length <= 0 || width <= 0) {
            throw new IllegalArgumentException(
                    "Length and width must be finite and positive");
        }
    }
}

// Triangle record
record Triangle(double base, double height)
        implements Shape {

    public Triangle {
        if (!Double.isFinite(base)
                || !Double.isFinite(height)
                || base <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Base and height must be finite and positive");
        }
    }
}
    record Invoice(
        String invoiceId,
        String customerName,
        String item,
        int quantity,
        double unitPrice) {

    public Invoice {

        if (quantity <= 0
                || !Double.isFinite(unitPrice)
                || unitPrice <= 0) {

            throw new IllegalArgumentException(
                    "Invalid invoice details");
        }
    }

    public double totalAmount() {
        return quantity * unitPrice;
    }
}

public class ModernJavaLab {
    public static double calculateArea(Shape shape) {

    return switch (shape) {

        case Circle c ->
                Math.PI * c.radius() * c.radius();

        case Rectangle r ->
                r.length() * r.width();

        case Triangle t ->
                0.5 * t.base() * t.height();
    };
}   
public static String generateInvoiceEmail(Invoice invoice) {

    return """
            ----------------------------------------
                       INVOICE EMAIL
            ----------------------------------------

            Dear %s,

            Thank you for your purchase.

            Invoice ID : %s
            Item       : %s
            Quantity   : %d
            Unit Price : INR %.2f
            Total      : INR %.2f

            Regards,
            Billing Team

            ----------------------------------------
            """.formatted(
                    invoice.customerName(),
                    invoice.invoiceId(),
                    invoice.item(),
                    invoice.quantity(),
                    invoice.unitPrice(),
                    invoice.totalAmount()
            );
}
    public static void demonstrateImmutableCollections() {

    System.out.println("\n4. IMMUTABLE COLLECTIONS");

    // Immutable List
    List<String> items = List.of(
            "Laptop", "Keyboard", "Mouse");

    System.out.println("Immutable List: " + items);

    // Immutable Set
    Set<String> categories = Set.of(
            "Hardware", "Software", "Network");

    System.out.println("Immutable Set: " + categories);

    // Immutable Map
    Map<String, Integer> prices = Map.of(
            "Laptop", 50000,
            "Keyboard", 1500,
            "Mouse", 750
    );

    System.out.println("Immutable Map: " + prices);

    System.out.println("Mouse Price: INR "
            + prices.get("Mouse"));

    // Deliberate modification attempt
    System.out.println("\nAttempting to modify List.of():");

    try {
        items.add("Monitor");

    } catch (UnsupportedOperationException e) {

        System.out.println(
                "UnsupportedOperationException caught!");

        System.out.println(
                "Immutable collections cannot be modified.");
    }

    System.out.println("Original List: " + items);

    // Create a mutable copy
    List<String> mutableItems = new ArrayList<>(items);

    mutableItems.add("Monitor");

    System.out.println("Mutable Copy: " + mutableItems);
}
    public static void demonstrateStringMethods() {

    System.out.println("\n5. MODERN STRING METHODS");

    Scanner scanner = new Scanner(System.in);

    System.out.print("Enter customer name: ");

    String rawInput = scanner.nextLine();

    // Remove leading and trailing whitespace
    String cleanedInput = rawInput.strip();

    System.out.println("Original Input: [" + rawInput + "]");
    System.out.println("Cleaned Input: [" + cleanedInput + "]");

    // Check whether input is blank
    if (cleanedInput.isBlank()) {

        System.out.println("Customer name cannot be blank.");

    } else {

        System.out.println("Valid Customer: " + cleanedInput);
    }

    // isEmpty vs isBlank
    String blankText = "   ";

    System.out.println("\nisEmpty(): "
            + blankText.isEmpty());

    System.out.println("isBlank(): "
            + blankText.isBlank());

    // Process multiline strings
    String departments = """
            Hardware
            Software
            Network
            """;

    System.out.println("\nDepartments:");

    departments.lines()
            .forEach(System.out::println);

    System.out.println("Total Departments: "
            + departments.lines().count());

    // Repeat a string
    System.out.println("-".repeat(40));

    scanner.close();
}
public static void demonstrateVar() {

    System.out.println(
            "\n6. LOCAL VARIABLE TYPE INFERENCE");

    var customerName = "Arun";

    var quantity = 2;

    var unitPrice = 750.00;

    var total = quantity * unitPrice;

    var shape = new Circle(5);

    var technologies = List.of(
            "Java", "Maven", "Git");

    System.out.println("Customer: " + customerName);

    System.out.println("Quantity: " + quantity);

    System.out.println("Unit Price: " + unitPrice);

    System.out.println("Total: " + total);

    System.out.println("Shape: " + shape);

    System.out.println("Technologies: " + technologies);

    System.out.println("\nInferred Types:");

    System.out.println("Customer: "
            + customerName.getClass().getSimpleName());

    System.out.println("Shape: "
            + shape.getClass().getSimpleName());

    System.out.println("Quantity: int");

    System.out.println("Unit Price: double");
}
    public static void main(String[] args) {

        System.out.println(
                "===== DAY 17: MODERN JAVA LAB =====");

        System.out.println(
                "\n1. RECORDS AND COMPACT CONSTRUCTORS");

        Circle circle = new Circle(5);
        Rectangle rectangle = new Rectangle(10, 4);
        Triangle triangle = new Triangle(6, 4);

        System.out.println(circle);
        System.out.println(rectangle);
        System.out.println(triangle);

        // Automatically generated accessor methods
        System.out.println("Circle radius: " + circle.radius());

        System.out.println("Rectangle length: "
                + rectangle.length());

        System.out.println("Triangle base: "
                + triangle.base());

        // Test record equality
        Circle anotherCircle = new Circle(5);

        System.out.println("Circles are equal: "
                + circle.equals(anotherCircle));

        // Test invalid dimensions
        System.out.println("\nValidation Test:");

        try {
            Circle invalidCircle = new Circle(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("Validation successful: "
                    + e.getMessage());
        }
        System.out.println(
        "\n2. SEALED INTERFACES AND PATTERN MATCHING");

Shape[] shapes = {circle, rectangle, triangle};

for (Shape shape : shapes) {

    double area = calculateArea(shape);

    System.out.printf(
            "%s Area: %.2f%n",
            shape.getClass().getSimpleName(),
            area
    );
}

// Pattern matching using instanceof
Shape selectedShape = circle;

if (selectedShape instanceof Circle c) {

    System.out.println(
            "Pattern matching radius: " + c.radius());
}
System.out.println(
        "\n3. TEXT BLOCKS - INVOICE EMAIL");
        

Invoice invoice = new Invoice(
        "INV-1001",
        "Arun",
        "Java Programming Book",
        2,
        750.00
);

String invoiceEmail = generateInvoiceEmail(invoice);

System.out.println(invoiceEmail);
demonstrateImmutableCollections();
demonstrateStringMethods();
demonstrateVar();

System.out.println(
        "\n===== DAY 17 LAB COMPLETED =====");
    }
}