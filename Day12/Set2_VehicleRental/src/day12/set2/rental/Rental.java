package day12.set2.rental;

/**
 * Composition (HAS-A): a Rental owns a Vehicle and a Customer. It does not
 * extend either of them, so the two can vary independently.
 */
public class Rental {

    private final Vehicle vehicle;
    private final Customer customer;
    private final int daysUsed;
    private final int lateDays;

    public Rental(Vehicle vehicle, Customer customer, int daysUsed, int lateDays) {
        this.vehicle = vehicle;
        this.customer = customer;
        this.daysUsed = daysUsed;
        this.lateDays = lateDays;
    }

    public Vehicle vehicle() {
        return vehicle;
    }

    public Customer customer() {
        return customer;
    }

    public int daysUsed() {
        return daysUsed;
    }

    public int lateDays() {
        return lateDays;
    }

    public double rentalAmount() {
        return daysUsed * vehicle.dailyRate() + vehicle.lateFee(lateDays);
    }
}
