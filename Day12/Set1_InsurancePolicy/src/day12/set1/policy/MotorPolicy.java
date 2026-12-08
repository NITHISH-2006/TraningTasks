package day12.set1.policy;

public class MotorPolicy extends Policy {

    private final double basePremium;
    private final int vehicleAgeYears;
    private final int engineCc;

    public MotorPolicy(String policyNumber, String holderName, PolicyStatus status,
                       double basePremium, int vehicleAgeYears, int engineCc) {
        super(policyNumber, holderName, status);
        this.basePremium = basePremium;
        this.vehicleAgeYears = vehicleAgeYears;
        this.engineCc = engineCc;
    }

    @Override
    public double calculatePremium() {
        var ageLoading = basePremium * 0.05 * Math.max(0, 3 - vehicleAgeYears);
        var engineLoading = engineCc * 0.45;
        return basePremium + ageLoading + engineLoading;
    }

    @Override
    public String product() {
        return "Motor";
    }
}
