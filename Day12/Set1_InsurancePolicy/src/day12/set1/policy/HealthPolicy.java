package day12.set1.policy;

public class HealthPolicy extends Policy {

    private final double basePremium;
    private final int memberAge;
    private final int familySize;

    public HealthPolicy(String policyNumber, String holderName, PolicyStatus status,
                        double basePremium, int memberAge, int familySize) {
        super(policyNumber, holderName, status);
        this.basePremium = basePremium;
        this.memberAge = memberAge;
        this.familySize = familySize;
    }

    @Override
    public double calculatePremium() {
        var ageLoading = memberAge > 45 ? basePremium * 0.30 : basePremium * 0.10;
        var familyLoading = basePremium * 0.15 * Math.max(0, familySize - 1);
        return basePremium + ageLoading + familyLoading;
    }

    @Override
    public String product() {
        return "Health";
    }
}
