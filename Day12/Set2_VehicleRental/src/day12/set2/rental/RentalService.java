package day12.set2.rental;

/**
 * Extracted from the original "God class": this class now owns billing only.
 */
public class RentalService {

    public double totalFor(Rental rental) {
        return rental.rentalAmount();
    }

    public double insuranceFor(Rental rental) {
        if (rental.vehicle() instanceof Insurable insurable) {
            return insurable.insurancePremium();
        }
        return 0.0;
    }

    public double grandTotal(Rental[] rentals) {
        double total = 0;
        for (Rental rental : rentals) {
            total += totalFor(rental);
        }
        return total;
    }
}
