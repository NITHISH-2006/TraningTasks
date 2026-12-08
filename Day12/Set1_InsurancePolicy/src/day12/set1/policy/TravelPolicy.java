package day12.set1.policy;

public class TravelPolicy extends Policy {

    private final double dailyRate;
    private final int tripDays;
    private final int travellers;
    private final String zone;

    public TravelPolicy(String policyNumber, String holderName, PolicyStatus status,
                        double dailyRate, int tripDays, int travellers, String zone) {
        super(policyNumber, holderName, status);
        this.dailyRate = dailyRate;
        this.tripDays = tripDays;
        this.travellers = travellers;
        this.zone = zone;
    }

    @Override
    public double calculatePremium() {
        var zoneLoading = switch (zone) {
            case "DOMESTIC" -> 1.0;
            case "ASIA" -> 1.25;
            case "WORLD" -> 1.6;
            default -> throw new IllegalArgumentException("Unknown zone: " + zone);
        };
        return dailyRate * tripDays * travellers * zoneLoading;
    }

    @Override
    public String product() {
        return "Travel";
    }
}
