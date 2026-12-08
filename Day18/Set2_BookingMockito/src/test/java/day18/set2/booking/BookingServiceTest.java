package day18.set2.booking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Day 18 Set 2 - BookingService with Mockito")
@Tag("unit")
class BookingServiceTest {

    @Mock
    private BookingDao bookingDao;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private BookingService bookingService;

    @Test
    @DisplayName("successful booking charges once, saves once and captures the booking")
    void successfulBooking() throws Exception {
        when(bookingDao.availableSeats("SHOW-1")).thenReturn(10);

        Booking result = bookingService.createBooking("U1", "SHOW-1", 2);

        ArgumentCaptor<Booking> savedCaptor = ArgumentCaptor.forClass(Booking.class);
        ArgumentCaptor<BigDecimal> amountCaptor = ArgumentCaptor.forClass(BigDecimal.class);

        verify(bookingDao, times(1)).save(savedCaptor.capture());
        verify(paymentGateway, times(1)).charge(eq("U1"), amountCaptor.capture());

        Booking saved = savedCaptor.getValue();
        assertAll(
                () -> assertEquals("CONFIRMED", result.status()),
                () -> assertEquals("U1", saved.userId()),
                () -> assertEquals("SHOW-1", saved.showId()),
                () -> assertEquals(2, saved.seats()),
                () -> assertEquals(new BigDecimal("500.00"), saved.amount()),
                () -> assertEquals(new BigDecimal("500.00"), amountCaptor.getValue()));
    }

    @Test
    @DisplayName("payment failure throws BookingException and never saves")
    void paymentFailure() throws Exception {
        when(bookingDao.availableSeats("SHOW-1")).thenReturn(10);
        doThrow(new PaymentGatewayException("card declined"))
                .when(paymentGateway).charge(anyString(), any(BigDecimal.class));

        BookingException ex = assertThrows(BookingException.class,
                () -> bookingService.createBooking("U1", "SHOW-1", 2));

        assertAll(
                () -> assertTrue(ex.getMessage().contains("payment failed")),
                () -> assertInstanceOf(PaymentGatewayException.class, ex.getCause()));
        verify(bookingDao, never()).save(any(Booking.class));
        verify(paymentGateway).charge(eq("U1"), any(BigDecimal.class));
    }

    @Test
    @DisplayName("database failure after payment propagates and the charge already happened")
    void databaseFailure() throws Exception {
        when(bookingDao.availableSeats("SHOW-1")).thenReturn(10);
        doThrow(new PersistenceException("db down")).when(bookingDao).save(any(Booking.class));

        assertThrows(PersistenceException.class,
                () -> bookingService.createBooking("U1", "SHOW-1", 1));

        verify(paymentGateway).charge(eq("U1"), any(BigDecimal.class));
        verify(bookingDao).save(any(Booking.class));
    }

    @Test
    @DisplayName("insufficient seats rejects before any payment or save")
    void rejectsWhenNotEnoughSeats() {
        when(bookingDao.availableSeats("SHOW-2")).thenReturn(1);

        BookingException ex = assertThrows(BookingException.class,
                () -> bookingService.createBooking("U1", "SHOW-2", 3));

        assertTrue(ex.getMessage().contains("not enough seats"));
        verifyNoInteractions(paymentGateway);
        verify(bookingDao, never()).save(any(Booking.class));
    }

    @ParameterizedTest(name = "seats {0} is invalid")
    @ValueSource(ints = {0, -1, 7, 100})
    @DisplayName("seat count outside 1..6 is rejected before touching collaborators")
    void rejectsInvalidSeatCounts(int seats) {
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("U1", "SHOW-1", seats));
        verifyNoInteractions(bookingDao, paymentGateway);
    }

    @ParameterizedTest(name = "seats {0} with {1} available is allowed")
    @CsvSource({"1, 1", "2, 5", "6, 6"})
    @DisplayName("booking succeeds when requested seats are available")
    void allowsWhenSeatsAvailable(int seats, int available) throws Exception {
        when(bookingDao.availableSeats("SHOW-3")).thenReturn(available);

        Booking booking = bookingService.createBooking("U1", "SHOW-3", seats);

        assertEquals(seats, booking.seats());
        verify(bookingDao).save(any(Booking.class));
        verify(paymentGateway).charge(eq("U1"), any(BigDecimal.class));
    }

    @ParameterizedTest(name = "seats {0} with {1} available is rejected")
    @CsvSource({"2, 1", "3, 2", "6, 5"})
    @DisplayName("booking is rejected when requested seats exceed availability")
    void rejectsWhenSeatsExceedAvailability(int seats, int available) {
        when(bookingDao.availableSeats("SHOW-3")).thenReturn(available);

        assertThrows(BookingException.class,
                () -> bookingService.createBooking("U1", "SHOW-3", seats));
        verifyNoInteractions(paymentGateway);
    }

    @Test
    @DisplayName("findBooking returns the Optional from the DAO when present")
    void findBookingPresent() {
        Booking booking = new Booking("B1", "U1", "SHOW-1", 2, "CONFIRMED", new BigDecimal("500.00"));
        when(bookingDao.findById("B1")).thenReturn(Optional.of(booking));

        assertEquals(Optional.of(booking), bookingService.findBooking("B1"));
    }

    @Test
    @DisplayName("findBooking returns empty when the DAO finds nothing")
    void findBookingEmpty() {
        when(bookingDao.findById("X")).thenReturn(Optional.empty());

        assertTrue(bookingService.findBooking("X").isEmpty());
    }

    @Test
    @DisplayName("activeBookings keeps only CONFIRMED and sorts by show then id")
    void activeBookingsFiltersAndSorts() {
        Booking first = new Booking("B2", "U1", "SHOW-B", 1, "CONFIRMED", new BigDecimal("250.00"));
        Booking cancelled = new Booking("B1", "U1", "SHOW-A", 1, "CANCELLED", new BigDecimal("250.00"));
        Booking second = new Booking("B3", "U1", "SHOW-A", 2, "CONFIRMED", new BigDecimal("500.00"));
        when(bookingDao.findByUser("U1")).thenReturn(List.of(first, cancelled, second));

        List<Booking> active = bookingService.activeBookings("U1");

        assertAll(
                () -> assertEquals(2, active.size()),
                () -> assertEquals(List.of("B3", "B2"), active.stream().map(Booking::id).toList()),
                () -> assertTrue(active.stream().allMatch(b -> "CONFIRMED".equals(b.status()))));
    }

    @ParameterizedTest(name = "{0} seats costs {1}")
    @CsvSource({"1, 250.00", "3, 750.00", "6, 1500.00"})
    @DisplayName("quote scales the seat price")
    void quoteScales(int seats, String expected) {
        assertEquals(new BigDecimal(expected), bookingService.quote(seats));
    }

    @ParameterizedTest(name = "quote rejects {0} seats")
    @ValueSource(ints = {0, 7})
    @DisplayName("quote rejects out-of-range seat counts")
    void quoteRejectsInvalidCount(int seats) {
        assertThrows(IllegalArgumentException.class, () -> bookingService.quote(seats));
    }
}

