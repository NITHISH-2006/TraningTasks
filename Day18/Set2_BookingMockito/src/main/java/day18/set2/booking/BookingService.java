package day18.set2.booking;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BookingService {

    static final BigDecimal PRICE_PER_SEAT = new BigDecimal("250.00");
    static final int MIN_SEATS = 1;
    static final int MAX_SEATS = 6;

    private final BookingDao bookingDao;
    private final PaymentGateway paymentGateway;

    public BookingService(BookingDao bookingDao, PaymentGateway paymentGateway) {
        this.bookingDao = bookingDao;
        this.paymentGateway = paymentGateway;
    }

    public Booking createBooking(String userId, String showId, int seats) throws BookingException {
        if (seats < MIN_SEATS || seats > MAX_SEATS) {
            throw new IllegalArgumentException("seats must be between " + MIN_SEATS + " and " + MAX_SEATS);
        }
        int available = bookingDao.availableSeats(showId);
        if (seats > available) {
            throw new BookingException("not enough seats: requested " + seats + ", available " + available);
        }
        BigDecimal amount = quote(seats);
        try {
            paymentGateway.charge(userId, amount);
        } catch (PaymentGatewayException ex) {
            throw new BookingException("payment failed: " + ex.getMessage(), ex);
        }
        Booking booking = new Booking(UUID.randomUUID().toString(), userId, showId, seats, "CONFIRMED", amount);
        bookingDao.save(booking);
        return booking;
    }

    public Optional<Booking> findBooking(String bookingId) {
        return bookingDao.findById(bookingId);
    }

    public List<Booking> activeBookings(String userId) {
        return bookingDao.findByUser(userId).stream()
                .filter(booking -> "CONFIRMED".equals(booking.status()))
                .sorted(Comparator.comparing(Booking::showId).thenComparing(Booking::id))
                .toList();
    }

    public BigDecimal quote(int seats) {
        if (seats < MIN_SEATS || seats > MAX_SEATS) {
            throw new IllegalArgumentException("seats must be between " + MIN_SEATS + " and " + MAX_SEATS);
        }
        return PRICE_PER_SEAT.multiply(BigDecimal.valueOf(seats));
    }
}
