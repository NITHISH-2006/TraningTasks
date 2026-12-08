package day12.set2.rental;

public class Car extends Vehicle implements Insurable {

    private final int seats;

    public Car(String registrationNumber, int seats) {
        super(registrationNumber, VehicleType.CAR);
        this.seats = seats;
    }

    @Override
    public double lateFee(int days) {
        return Math.max(0, days) * dailyRate() * 0.20;
    }

    @Override
    public double insurancePremium() {
        return dailyRate() * INSURANCE_RATE * seats;
    }

    @Override
    public String description() {
        return "Car (" + seats + " seats)";
    }
}
