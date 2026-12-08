package day12.set2.rental;

public abstract class Vehicle {

    private final String registrationNumber;
    private final VehicleType type;

    protected Vehicle(String registrationNumber, VehicleType type) {
        this.registrationNumber = validate(registrationNumber);
        this.type = type;
    }

    private static String validate(String registrationNumber) {
        if (registrationNumber == null || !registrationNumber.matches("[A-Z]{2}-\\d{2}-[A-Z]{1,2}-\\d{4}")) {
            throw new IllegalArgumentException("Invalid registration number: " + registrationNumber);
        }
        return registrationNumber;
    }

    public final String registrationNumber() {
        return registrationNumber;
    }

    public final VehicleType type() {
        return type;
    }

    public final double dailyRate() {
        return type.dailyRate();
    }

    public abstract double lateFee(int days);

    public abstract String description();
}
