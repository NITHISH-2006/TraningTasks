package day17.set1.order;

import java.math.BigDecimal;

public record OrderSummary(int id, String product, int quantity, String status, BigDecimal amount) {
}
