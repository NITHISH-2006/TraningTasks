package day12.set2.rental;

public class Van extends Vehicle implements Insurable {

    private final double cargoTonnes;

    public Van(String registrationNumber, double cargoTonnes) {
        super(registrationNumber, VehicleType.VAN);
        this.cargoTonnes = cargoTonnes;
    }

    @Override
    public double lateFee(int days) {
        return Math.max(0, days) * dailyRate() * 0.25;
    }

    @Override
    public double insurancePremium() {
        return dailyRate() * INSURANCE_RATE * (1 + cargoTonnes);
    }

    @Override
    public String policyCover() {
        return "Goods in transit + comprehensive";
    }

    @Override
    public String description() {
        return "Van (" + cargoTonnes + "t)";
    }
}
