package day16.set3.sales;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class SalesAnalyticsApp {

    private static final String[] CATEGORIES = {"Electronics", "Clothing", "Grocery", "Books", "Sports"};
    private static final String[] REGIONS = {"North", "South", "East", "West"};
    private static final Map<String, String[]> PRODUCTS = Map.of(
            "Electronics", new String[]{"Laptop", "Phone", "Tablet", "Headphones"},
            "Clothing", new String[]{"Shirt", "Jeans", "Jacket", "Shoes"},
            "Grocery", new String[]{"Rice", "Coffee", "Tea", "Oil"},
            "Books", new String[]{"Novel", "Textbook", "Comic", "Atlas"},
            "Sports", new String[]{"Bat", "Ball", "Racket", "Gloves"});

    public static void main(String[] args) throws IOException {
        Path base = args.length > 0 ? Path.of(args[0]) : Path.of(".");
        Path dataDir = base.resolve("data");
        Path outputDir = base.resolve("output");
        Files.createDirectories(dataDir);
        Files.createDirectories(outputDir);
        Path csv = dataDir.resolve("orders.csv");

        int generated = generateCsv(csv, 10_000);

        List<Order> orders;
        try (var lines = Files.lines(csv)) {
            orders = lines.skip(1).map(SalesAnalyticsApp::parseOrder).toList();
        }

        System.out.println("DAY 16 SET 3 - SALES ANALYTICS (STREAM API)");
        System.out.println("Generated " + generated + " orders -> " + base.relativize(csv));
        System.out.println("Loaded " + orders.size() + " orders");
        System.out.println();

        Map<String, Long> statusCounts = orders.stream()
                .collect(Collectors.groupingBy(Order::status, Collectors.counting()));
        System.out.println("Status breakdown (groupingBy + counting):");
        statusCounts.forEach((status, count) ->
                System.out.printf(Locale.US, "  %-10s %6d%n", status, count));

        Map<Boolean, Long> completedPartition = orders.stream()
                .collect(Collectors.partitioningBy(o -> o.status().equals("COMPLETED"), Collectors.counting()));
        System.out.println("Completed vs rest (partitioningBy):");
        System.out.println("  completed=" + completedPartition.get(true) + ", other=" + completedPartition.get(false));

        List<Order> completed = orders.stream()
                .filter(o -> o.status().equals("COMPLETED"))
                .toList();

        TreeMap<String, Double> revenueByCategory = completed.stream()
                .collect(Collectors.groupingBy(Order::category, TreeMap::new, Collectors.summingDouble(Order::amount)));
        System.out.println();
        System.out.println("Revenue by category - completed only (TreeMap = sorted):");
        revenueByCategory.forEach((category, revenue) ->
                System.out.printf(Locale.US, "  %-12s %14.2f%n", category, revenue));

        TreeMap<String, TreeMap<String, Double>> regionCategory = completed.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new,
                        Collectors.groupingBy(Order::category, TreeMap::new, Collectors.summingDouble(Order::amount))));
        System.out.println();
        System.out.println("2D grouping revenue: region -> category");
        regionCategory.forEach((region, byCategory) -> {
            System.out.println("  " + region);
            byCategory.forEach((category, revenue) ->
                    System.out.printf(Locale.US, "    %-12s %12.2f%n", category, revenue));
        });

        System.out.println();
        System.out.println("Top 5 products by revenue (groupingBy + summingDouble + sorted + limit):");
        List<Map.Entry<String, Double>> top = completed.stream()
                .collect(Collectors.groupingBy(Order::product, Collectors.summingDouble(Order::amount)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .toList();
        int rank = 1;
        for (Map.Entry<String, Double> entry : top) {
            System.out.printf(Locale.US, "  %d. %-12s %14.2f%n", rank++, entry.getKey(), entry.getValue());
        }

        TreeMap<String, Double> avgByRegion = completed.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new, Collectors.averagingDouble(Order::amount)));
        System.out.println();
        System.out.println("Average order value per region (averagingDouble):");
        avgByRegion.forEach((region, avg) ->
                System.out.printf(Locale.US, "  %-6s %12.2f%n", region, avg));

        Summary overall = completed.stream().collect(summaryCollector());
        System.out.println();
        System.out.println("Custom Collector.of summary (single pass: count/sum/min/max):");
        System.out.printf(Locale.US, "  completed count=%d sum=%.2f avg=%.2f min=%.2f max=%.2f%n",
                overall.count(), overall.sum(), overall.average(), overall.min(), overall.max());

        TreeMap<String, Summary> summaryByCategory = completed.stream()
                .collect(Collectors.groupingBy(Order::category, TreeMap::new, summaryCollector()));
        System.out.println("  per category:");
        summaryByCategory.forEach((category, s) ->
                System.out.printf(Locale.US, "    %-12s n=%-5d avg=%10.2f min=%8.2f max=%10.2f%n",
                        category, s.count(), s.average(), s.min(), s.max()));

        Object[] teed = completed.stream().collect(Collectors.teeing(
                Collectors.counting(),
                Collectors.summingDouble(Order::amount),
                (count, sum) -> new Object[]{count, sum}));
        System.out.println();
        System.out.println("Single traversal via Collectors.teeing (count + sum at once):");
        System.out.printf(Locale.US, "  count=%s, revenue=%.2f%n", teed[0], teed[1]);

        System.out.println();
        System.out.println("Why forEach with a shared mutable list is unsafe under parallelStream:");
        List<String> unsafe = new ArrayList<>();
        try {
            orders.parallelStream().forEach(o -> unsafe.add(o.orderId()));
        } catch (RuntimeException ex) {
            System.out.println("  unsafe forEach threw " + ex.getClass().getSimpleName());
        }
        List<String> safe = orders.parallelStream().map(Order::orderId).collect(Collectors.toList());
        System.out.println("  unsafe size=" + unsafe.size() + " (expected " + orders.size()
                + ", lost=" + (orders.size() - unsafe.size()) + ")");
        System.out.println("  safe   size=" + safe.size() + " (collect keeps every element)");
        System.out.println("  ArrayList.add is not thread-safe: use collect / concurrent collectors, never shared mutation in forEach.");
    }

    private static Collector<Order, double[], Summary> summaryCollector() {
        return Collector.of(
                () -> new double[]{0, 0, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY},
                (acc, order) -> {
                    acc[0]++;
                    acc[1] += order.amount();
                    acc[2] = Math.min(acc[2], order.amount());
                    acc[3] = Math.max(acc[3], order.amount());
                },
                (left, right) -> {
                    left[0] += right[0];
                    left[1] += right[1];
                    left[2] = Math.min(left[2], right[2]);
                    left[3] = Math.max(left[3], right[3]);
                    return left;
                },
                acc -> new Summary((long) acc[0], acc[1],
                        acc[2] == Double.POSITIVE_INFINITY ? 0 : acc[2],
                        acc[3] == Double.NEGATIVE_INFINITY ? 0 : acc[3]));
    }

    private static Order parseOrder(String line) {
        String[] parts = line.split(",");
        return new Order(parts[0], Integer.parseInt(parts[1].strip()), parts[2], parts[3], parts[4],
                Double.parseDouble(parts[5].strip()), parts[6], LocalDate.parse(parts[7].strip()));
    }

    private static int generateCsv(Path csv, int count) throws IOException {
        List<String> lines = new ArrayList<>(count + 1);
        lines.add("orderId,customerId,product,category,region,amount,status,date");
        LocalDate start = LocalDate.of(2024, 1, 1);
        for (int i = 1; i <= count; i++) {
            String category = CATEGORIES[i % CATEGORIES.length];
            String[] products = PRODUCTS.get(category);
            String product = products[i % products.length];
            String region = REGIONS[(i / CATEGORIES.length) % REGIONS.length];
            String status;
            if (i % 10 == 0) {
                status = "CANCELLED";
            } else if (i % 10 == 1) {
                status = "REFUNDED";
            } else if (i % 3 == 0) {
                status = "PENDING";
            } else {
                status = "COMPLETED";
            }
            double amount = Math.round((50 + (i * 37 % 950) + (i % 7) * 0.99) * 100.0) / 100.0;
            LocalDate date = start.plusDays(i % 90);
            lines.add(String.format(Locale.US, "ORD-%05d,%d,%s,%s,%s,%.2f,%s,%s",
                    i, 1000 + i % 300, product, category, region, amount, status, date));
        }
        Files.write(csv, lines);
        return count;
    }
}
