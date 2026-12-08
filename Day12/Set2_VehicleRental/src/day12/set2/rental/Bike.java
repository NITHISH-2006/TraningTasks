package day12.set2.rental;

public class Bike extends Vehicle {

    private final int engineCc;

    public Bike(String registrationNumber, int engineCc) {
        super(registrationNumber, VehicleType.BIKE);
        this.engineCc = engineCc;
    }

    @Override
    public double lateFee(int days) {
        return Math.max(0, days) * 150.0;
    }

    @Override
    public String description() {
        return "Bike (" + engineCc + "cc)";
    }
}
