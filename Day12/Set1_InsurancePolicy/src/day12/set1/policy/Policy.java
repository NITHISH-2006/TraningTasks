package day12.set1.policy;

public abstract class Policy {

    private final String policyNumber;
    private final String holderName;
    private PolicyStatus status;

    protected Policy(String policyNumber, String holderName, PolicyStatus status) {
        this.policyNumber = validate(policyNumber);
        this.holderName = holderName;
        this.status = status;
    }

    private static String validate(String policyNumber) {
        if (policyNumber == null || !policyNumber.matches("POL-\\d{4}")) {
            throw new IllegalArgumentException("Invalid policy number: " + policyNumber);
        }
        return policyNumber;
    }

    public final String policyNumber() {
        return policyNumber;
    }

    public final String holderName() {
        return holderName;
    }

    public final PolicyStatus status() {
        return status;
    }

    public final void setStatus(PolicyStatus status) {
        this.status = status;
    }

    public abstract double calculatePremium();

    public abstract String product();

    @Override
    public String toString() {
        return String.format("%-9s %-9s %-11s %-18s %12.2f",
                policyNumber, status, product(), holderName, calculatePremium());
    }
}
