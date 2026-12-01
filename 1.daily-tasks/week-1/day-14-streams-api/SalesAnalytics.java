import java.util.*;
import java.util.stream.*;

class Order {

    private int orderId;
    private String customer;
    private String product;
    private String category;
    private double price;
    private int quantity;
    private String status;

    public Order(int orderId, String customer, String product,
                 String category, double price, int quantity,
                 String status) {

        this.orderId = orderId;
        this.customer = customer;
        this.product = product;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomer() {
        return customer;
    }

    public String getProduct() {
        return product;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public double getRevenue() {
        return price * quantity;
    }
}

public class SalesAnalytics {

    public static void main(String[] args) {

        List<Order> orders = new ArrayList<>();
        Random random = new Random(42);

        String[] products = {
            "Laptop", "Mouse", "Keyboard",
            "Chair", "Table", "Notebook"
        };

        String[] categories = {
            "Electronics", "Electronics", "Electronics",
            "Furniture", "Furniture", "Stationery"
        };

        double[] prices = {
            55000, 800, 1500, 3000, 5000, 100
        };

        String[] statuses = {
            "COMPLETED", "PENDING", "CANCELLED"
        };

        // Generate 1000 sample orders
        for (int i = 1; i <= 1000; i++) {

            int index = random.nextInt(products.length);

            orders.add(new Order(
                i,
                "Customer" + (random.nextInt(100) + 1),
                products[index],
                categories[index],
                prices[index],
                random.nextInt(5) + 1,
                statuses[random.nextInt(statuses.length)]
            ));
        }

        System.out.println("===== SALES ANALYTICS =====");
        System.out.println("Total Orders: " + orders.size());

        // 1. Revenue by category
        System.out.println("\n=== REVENUE BY CATEGORY ===");

        Map<String, Double> revenueByCategory = orders.stream()
                .filter(o -> o.getStatus().equals("COMPLETED"))
                .collect(Collectors.groupingBy(
                        Order::getCategory,
                        Collectors.summingDouble(Order::getRevenue)
                ));

        revenueByCategory.forEach((category, revenue) ->
                System.out.println(category + ": Rs." + revenue));

        // 2. Top 3 customers by revenue
        System.out.println("\n=== TOP 3 CUSTOMERS ===");

        orders.stream()
                .filter(o -> o.getStatus().equals("COMPLETED"))
                .collect(Collectors.groupingBy(
                        Order::getCustomer,
                        Collectors.summingDouble(Order::getRevenue)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue()
                        .reversed())
                .limit(3)
                .forEach(entry -> System.out.println(
                        entry.getKey() + ": Rs." + entry.getValue()
                ));

        // 3. Partition orders by status
        System.out.println("\n=== ORDER PARTITIONING ===");

        Map<Boolean, List<Order>> partitionedOrders = orders.stream()
                .collect(Collectors.partitioningBy(
                        o -> o.getStatus().equals("COMPLETED")
                ));

        System.out.println("Completed Orders: "
                + partitionedOrders.get(true).size());

        System.out.println("Other Orders: "
                + partitionedOrders.get(false).size());

        // 4. Average basket size
        System.out.println("\n=== AVERAGE BASKET SIZE ===");

        double averageBasketSize = orders.stream()
                .collect(Collectors.averagingInt(Order::getQuantity));

        System.out.printf("Average Items per Order: %.2f%n",
                averageBasketSize);

        // 5. Comma-separated product list
        System.out.println("\n=== PRODUCT LIST ===");

        String productList = orders.stream()
                .map(Order::getProduct)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println(productList);

        // 6. Order count by status
        System.out.println("\n=== ORDERS BY STATUS ===");

        Map<String, Long> ordersByStatus = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getStatus,
                        Collectors.counting()
                ));

        ordersByStatus.forEach((status, count) ->
                System.out.println(status + ": " + count));

        // 7. Revenue statistics
        System.out.println("\n=== REVENUE STATISTICS ===");

        DoubleSummaryStatistics statistics = orders.stream()
                .filter(o -> o.getStatus().equals("COMPLETED"))
                .collect(Collectors.summarizingDouble(
                        Order::getRevenue
                ));

        System.out.println("Total Revenue: Rs." + statistics.getSum());
        System.out.println("Minimum Revenue: Rs." + statistics.getMin());
        System.out.println("Maximum Revenue: Rs." + statistics.getMax());
        System.out.println("Average Revenue: Rs." + statistics.getAverage());

        // 8. Sequential vs parallel stream
        System.out.println("\n=== PERFORMANCE COMPARISON ===");

        long start = System.nanoTime();

        double sequentialResult = orders.stream()
                .mapToDouble(o -> heavyCalculation(o.getRevenue()))
                .sum();

        long sequentialTime = System.nanoTime() - start;

        start = System.nanoTime();

        double parallelResult = orders.parallelStream()
                .mapToDouble(o -> heavyCalculation(o.getRevenue()))
                .sum();

        long parallelTime = System.nanoTime() - start;

        System.out.println("Sequential Result: " + sequentialResult);
        System.out.println("Parallel Result: " + parallelResult);

        System.out.println("Sequential Time: "
                + sequentialTime / 1000000.0 + " ms");

        System.out.println("Parallel Time: "
                + parallelTime / 1000000.0 + " ms");
    }

    private static double heavyCalculation(double value) {

        double result = 0;

        for (int i = 1; i <= 10000; i++) {
            result += Math.sqrt(value + i);
        }

        return result;
    }
}
