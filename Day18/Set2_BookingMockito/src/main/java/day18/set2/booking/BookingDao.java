package day18.set2.booking;

import java.util.List;
import java.util.Optional;

public interface BookingDao {

    int availableSeats(String showId);

    Optional<Booking> findById(String bookingId);

    void save(Booking booking);

    List<Booking> findByUser(String userId);
}
