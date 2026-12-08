package day15.set1.order;

import java.time.LocalDate;
import java.util.Set;
import java.util.function.Predicate;

public final class OrderRules {

    public static final LocalDate TODAY = LocalDate.of(2024, 3, 15);
    public static final Set<String> ALLOWED_PAYMENTS = Set.of("CARD", "UPI", "COD", "NETBANKING");

    private OrderRules() {
    }

    public static final Predicate<Order> AMOUNT_POSITIVE = order -> order.amount() > 0;

    public static final Predicate<Order> VALID_PINCODE =
            order -> order.pincode() != null && order.pincode().matches("\\d{6}");

    public static final Predicate<Order> STOCK_AVAILABLE = Order::stockAvailable;

    public static final Predicate<Order> COUPON_NOT_EXPIRED =
            order -> order.couponExpiry() == null || !order.couponExpiry().isBefore(TODAY);

    public static final Predicate<Order> PAYMENT_ALLOWED =
            order -> ALLOWED_PAYMENTS.contains(order.paymentMode());

    public static final Predicate<Order> VALID = AMOUNT_POSITIVE
            .and(VALID_PINCODE)
            .and(STOCK_AVAILABLE)
            .and(COUPON_NOT_EXPIRED)
            .and(PAYMENT_ALLOWED);
}
