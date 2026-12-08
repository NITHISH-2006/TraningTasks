package day15.set1.order;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public class OrderValidationApp {

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("O-001", "Asha", 2500, "560001", true, LocalDate.of(2024, 4, 1), "CARD"),
                new Order("O-002", "Rahul", 0, "560002", true, LocalDate.of(2024, 4, 1), "UPI"),
                new Order("O-003", "Neha", 1200, "56A001", true, LocalDate.of(2024, 4, 1), "CARD"),
                new Order("O-004", "Vikram", 800, "560004", false, LocalDate.of(2024, 4, 1), "COD"),
                new Order("O-005", "Sara", 1500, "560005", true, LocalDate.of(2024, 2, 1), "CARD"),
                new Order("O-006", "Imran", 950, "560006", true, null, "CRYPTO"),
                new Order("O-007", "Priya", 3000, "560007", true, LocalDate.of(2024, 5, 1), "UPI"),
                new Order("O-008", "Deepak", 450, "560008", true, LocalDate.of(2024, 3, 15), "COD"),
                new Order("O-009", "Rohan", -100, "560009", true, null, "CARD"),
                new Order("O-010", "Meera", 5000, "560010", true, LocalDate.of(2024, 6, 1), "NETBANKING"));

        System.out.println("DAY 15 SET 1 - ORDER VALIDATION RULES");
        System.out.println();

        System.out.println("Rule results per order:");
        System.out.printf(Locale.US, "%-6s %8s %-8s %-6s %-11s %-11s %-6s%n",
                "ID", "AMOUNT", "PINCODE", "STOCK", "COUPON", "PAYMENT", "VALID");
        System.out.println("-".repeat(64));
        for (Order order : orders) {
            System.out.printf(Locale.US, "%-6s %8.2f %-8s %-6s %-11s %-11s %-6s%n",
                    order.id(), order.amount(), order.pincode(), order.stockAvailable(),
                    order.couponExpiry() == null ? "none" : order.couponExpiry(),
                    order.paymentMode(), OrderRules.VALID.test(order));
        }

        System.out.println();
        System.out.println("Combined rule via and(...) - valid orders:");
        List<Order> valid = orders.stream()
                .filter(OrderRules.VALID)
                .toList();
        valid.forEach(order -> System.out.printf(Locale.US, "  %s %s Rs.%.2f%n",
                order.id(), order.customer(), order.amount()));

        long invalidCount = orders.stream().filter(OrderRules.VALID.negate()).count();
        System.out.println("  invalid (negate) = " + invalidCount + ", valid = " + valid.size());

        Predicate<Order> expressEligible = OrderRules.STOCK_AVAILABLE.and(OrderRules.PAYMENT_ALLOWED);
        long express = orders.stream().filter(expressEligible).count();
        System.out.println("  stock.and(paymentAllowed) = " + express);

        Predicate<Order> cheapOrHighValue = order -> order.amount() < 500;
        Predicate<Order> review = cheapOrHighValue.or(order -> order.amount() > 4000);
        System.out.println("  amount<500 or amount>4000 = "
                + orders.stream().filter(review).map(Order::id).collect(Collectors.joining(", ")));

        System.out.println();
        System.out.println("Function / BiFunction / UnaryOperator:");
        Function<Order, Double> lineAmount = Order::amount;
        BiFunction<Double, Double, Double> taxOf = (amount, rate) -> amount * rate;
        UnaryOperator<Double> round2 = value -> Math.round(value * 100) / 100.0;
        double subtotal = valid.stream().map(lineAmount).mapToDouble(Double::doubleValue).sum();
        double tax = round2.apply(taxOf.apply(subtotal, 0.18));
        double payable = round2.apply(subtotal + tax);
        System.out.printf(Locale.US, "  subtotal=%.2f, tax=%.2f, payable=%.2f%n", subtotal, tax, payable);

        System.out.println();
        System.out.println("Optional-based lookup:");
        orders.stream()
                .filter(OrderRules.VALID)
                .findFirst()
                .map(Order::id)
                .ifPresent(id -> System.out.println("  first valid id (map) = " + id));
        double missingAmount = findOrderById(orders, "O-404").map(Order::amount).orElse(0.0);
        System.out.println("  missing order amount orElse(0.0) = " + missingAmount);
        try {
            findOrderById(orders, "O-404").orElseThrow(
                    () -> new NoSuchElementException("Order O-404 not found"));
        } catch (NoSuchElementException ex) {
            System.out.println("  orElseThrow -> " + ex.getMessage());
        }

        System.out.println();
        System.out.println("Anonymous inner class rewritten as a lambda:");
        Predicate<Order> legacy = new Predicate<>() {
            @Override
            public boolean test(Order order) {
                return order.amount() >= 1000;
            }
        };
        double loyaltyThreshold = 1000;
        Predicate<Order> modern = order -> order.amount() >= loyaltyThreshold;
        System.out.println("  legacy.test(O-001)=" + legacy.test(orders.get(0))
                + ", modern.test(O-001)=" + modern.test(orders.get(0)));
        System.out.println("  effectively final capture: loyaltyThreshold is never reassigned,");
        System.out.println("  so the lambda may read it without a compile error.");
    }

    private static Optional<Order> findOrderById(List<Order> orders, String id) {
        return orders.stream().filter(order -> order.id().equals(id)).findFirst();
    }
}
