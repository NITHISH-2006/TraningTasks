package day12.set2.rental;

public enum VehicleType {
    CAR(2500.0),
    BIKE(800.0),
    VAN(3500.0);

    private final double dailyRate;

    VehicleType(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public double dailyRate() {
        return dailyRate;
    }
}
