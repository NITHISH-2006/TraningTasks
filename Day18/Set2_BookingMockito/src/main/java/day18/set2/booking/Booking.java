package day18.set2.booking;

import java.math.BigDecimal;

public record Booking(String id, String userId, String showId, int seats, String status, BigDecimal amount) {
}
