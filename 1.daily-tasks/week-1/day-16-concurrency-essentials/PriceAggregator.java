import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CompletableFuture;

public class PriceAggregator {

    // Simulate fetching a price from a supplier
    public static double fetchPrice(
            String supplier, double price, long delay) {

        System.out.println("Fetching price from " + supplier);

        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "Price fetching interrupted", e);
        }

        System.out.println(supplier + ": Rs." + price);

        return price;
    }

    // Simulate supplier failure
    public static double fetchPriceWithFailure(
            String supplier, long delay) {

        System.out.println("Fetching price from " + supplier);

        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "Price fetching interrupted", e);
        }

        throw new RuntimeException(
                supplier + " server is unavailable.");
    }

    // Approach 1: Sequential execution
    public static void sequentialExecution() {

        System.out.println("\n===== SEQUENTIAL EXECUTION =====");

        long startTime = System.nanoTime();

        double priceA = fetchPrice("Supplier A", 45000, 1000);
        double priceB = fetchPrice("Supplier B", 43500, 2000);
        double priceC = fetchPrice("Supplier C", 44000, 1500);

        double lowestPrice = Math.min(
                priceA, Math.min(priceB, priceC));

        long endTime = System.nanoTime();

        double executionTime =
                (endTime - startTime) / 1_000_000_000.0;

        System.out.println("\nLowest Price: Rs." + lowestPrice);

        System.out.printf(
                "Sequential Execution Time: %.2f seconds%n",
                executionTime);
    }

    // Approach 2: ExecutorService and Callable
    public static void executorExecution() {

        System.out.println(
                "\n===== EXECUTOR SERVICE EXECUTION =====");

        long startTime = System.nanoTime();

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            Callable<Double> taskA =
                    () -> fetchPrice("Supplier A", 45000, 1000);

            Callable<Double> taskB =
                    () -> fetchPrice("Supplier B", 43500, 2000);

            Callable<Double> taskC =
                    () -> fetchPrice("Supplier C", 44000, 1500);

            Future<Double> futureA = executor.submit(taskA);
            Future<Double> futureB = executor.submit(taskB);
            Future<Double> futureC = executor.submit(taskC);

            double priceA = futureA.get();
            double priceB = futureB.get();
            double priceC = futureC.get();

            double lowestPrice = Math.min(
                    priceA, Math.min(priceB, priceC));

            long endTime = System.nanoTime();

            double executionTime =
                    (endTime - startTime) / 1_000_000_000.0;

            System.out.println(
                    "\nLowest Price: Rs." + lowestPrice);

            System.out.printf(
                    "Executor Execution Time: %.2f seconds%n",
                    executionTime);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            System.out.println("Execution interrupted.");

        } catch (ExecutionException e) {

            System.out.println("Task failed: " + e.getCause());

        } finally {

            executor.shutdown();
        }
    }

    // Approach 3: CompletableFuture
    public static void completableFutureExecution() {

        System.out.println(
                "\n===== COMPLETABLE FUTURE EXECUTION =====");

        long startTime = System.nanoTime();

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            CompletableFuture<Double> futureA =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice(
                                    "Supplier A", 45000, 1000),
                            executor);

            CompletableFuture<Double> futureB =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice(
                                    "Supplier B", 43500, 2000),
                            executor);

            CompletableFuture<Double> futureC =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice(
                                    "Supplier C", 44000, 1500),
                            executor);

            // Wait for all suppliers
            CompletableFuture.allOf(
                    futureA, futureB, futureC).join();

            // Combine supplier prices
            CompletableFuture<Double> lowestPriceFuture =
                    futureA.thenCombine(futureB, Math::min)
                            .thenCombine(futureC, Math::min);

            // Transform the result
            CompletableFuture<String> formattedPrice =
                    lowestPriceFuture.thenApply(
                            price -> "Lowest Price: Rs." + price);

            String result = formattedPrice.join();

            long endTime = System.nanoTime();

            double executionTime =
                    (endTime - startTime) / 1_000_000_000.0;

            System.out.println("\n" + result);

            System.out.printf(
                    "CompletableFuture Execution Time: %.2f seconds%n",
                    executionTime);

        } finally {

            executor.shutdown();
        }
    }

    // Approach 4: Asynchronous failure handling
    public static void failureHandlingExecution() {

        System.out.println(
                "\n===== ASYNC FAILURE HANDLING =====");

        long startTime = System.nanoTime();

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            CompletableFuture<Double> futureA =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice(
                                    "Supplier A", 45000, 1000),
                            executor)
                    .exceptionally(ex -> {
                        System.out.println("Supplier A failed.");
                        return Double.POSITIVE_INFINITY;
                    });

            CompletableFuture<Double> futureB =
                    CompletableFuture.supplyAsync(
                            () -> fetchPriceWithFailure(
                                    "Supplier B", 2000),
                            executor)
                    .exceptionally(ex -> {
                        System.out.println(
                                "Supplier B failed: "
                                        + ex.getMessage());

                        return Double.POSITIVE_INFINITY;
                    });

            CompletableFuture<Double> futureC =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice(
                                    "Supplier C", 44000, 1500),
                            executor)
                    .exceptionally(ex -> {
                        System.out.println("Supplier C failed.");
                        return Double.POSITIVE_INFINITY;
                    });

            // Wait for all tasks
            CompletableFuture.allOf(
                    futureA, futureB, futureC).join();

            // Find the lowest available price
            double lowestPrice = futureA
                    .thenCombine(futureB, Math::min)
                    .thenCombine(futureC, Math::min)
                    .join();

            if (Double.isInfinite(lowestPrice)) {

                System.out.println(
                        "No suppliers are currently available.");

            } else {

                System.out.println(
                        "\nLowest Available Price: Rs."
                                + lowestPrice);
            }

            long endTime = System.nanoTime();

            double executionTime =
                    (endTime - startTime) / 1_000_000_000.0;

            System.out.printf(
                    "Failure Handling Execution Time: %.2f seconds%n",
                    executionTime);

            System.out.println(
                    "Application continued without crashing.");

        } finally {

            executor.shutdown();
        }
    }

    // Main method
    public static void main(String[] args) {

        System.out.println("===== PRICE AGGREGATOR =====");

        sequentialExecution();

        executorExecution();

        completableFutureExecution();

        failureHandlingExecution();

        System.out.println("\n===== PROGRAM COMPLETED =====");
    }
}