package day12.set2.rental;

public class RentalApp {

    public static void main(String[] args) {
        Rental[] rentals = {
                new Rental(new Car("KA-01-AB-1234", 5), new Customer("Asha Menon", "DL-1001"), 4, 0),
                new Rental(new Bike("KA-05-CD-8821", 150), new Customer("Rahul Verma", "DL-1002"), 3, 2),
                new Rental(new Van("TN-10-EF-4410", 1.5), new Customer("Neha Gupta", "DL-1003"), 2, 1),
                new Rental(new Car("MH-12-GH-7788", 7), new Customer("Sara Khan", "DL-1004"), 5, 3)
        };

        System.out.println("DAY 12 SET 2 - VEHICLE RENTAL SYSTEM");
        System.out.println("Composition: Rental HAS-A Vehicle and HAS-A Customer");
        System.out.println();
        new RentalPrinter().print(rentals);

        System.out.println();
        System.out.println("Abstract class vs interface in this design:");
        System.out.println("  Vehicle (abstract) shares fields/reg-no validation and a daily rate.");
        System.out.println("  Insurable (interface) is a capability; Car and Van implement it, Bike does not.");
        System.out.println("  A Vehicle therefore has one base class but may adopt many capabilities.");

        System.out.println();
        System.out.println("Refactor: the old God class did rental + billing + printing.");
        System.out.println("  Split into Rental (state), RentalService (billing) and RentalPrinter (output).");
        System.out.println("  Principle applied: Single Responsibility Principle (SRP).");
    }
}
