package day15.set1.order;

import java.time.LocalDate;

public record Order(String id, String customer, double amount, String pincode,
                    boolean stockAvailable, LocalDate couponExpiry, String paymentMode) {
}
