package day12.set2.rental;

import java.util.Locale;

/**
 * Extracted from the original "God class": presentation only.
 */
public class RentalPrinter {

    private final RentalService service = new RentalService();

    public void print(Rental[] rentals) {
        System.out.printf(Locale.US, "%-6s %-24s %-14s %5s %5s %12s %12s%n",
                "REG", "VEHICLE", "CUSTOMER", "DAYS", "LATE", "RENTAL", "INSURANCE");
        System.out.println("-".repeat(84));
        for (Rental rental : rentals) {
            System.out.printf(Locale.US, "%-6s %-24s %-14s %5d %5d %12.2f %12.2f%n",
                    rental.vehicle().registrationNumber(),
                    rental.vehicle().description(),
                    rental.customer().name(),
                    rental.daysUsed(),
                    rental.lateDays(),
                    service.totalFor(rental),
                    service.insuranceFor(rental));
        }
        System.out.printf(Locale.US, "%-58s %12.2f%n", "Rental grand total", service.grandTotal(rentals));
    }
}
