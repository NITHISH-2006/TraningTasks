package day12.set1.policy;

/**
 * Added in task 5 without touching the other policy classes: the open/closed
 * principle is satisfied because Policy is closed for modification but open for
 * extension through new subclasses.
 */
public class HomePolicy extends Policy {

    private final double propertyValue;
    private final double locationRiskFactor;

    public HomePolicy(String policyNumber, String holderName, PolicyStatus status,
                      double propertyValue, double locationRiskFactor) {
        super(policyNumber, holderName, status);
        this.propertyValue = propertyValue;
        this.locationRiskFactor = locationRiskFactor;
    }

    @Override
    public double calculatePremium() {
        return propertyValue * 0.0015 * locationRiskFactor;
    }

    @Override
    public String product() {
        return "Home";
    }
}
