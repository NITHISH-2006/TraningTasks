package day16.set3.sales;

import java.time.LocalDate;

public record Order(String orderId, int customerId, String product, String category,
                    String region, double amount, String status, LocalDate date) {
}
