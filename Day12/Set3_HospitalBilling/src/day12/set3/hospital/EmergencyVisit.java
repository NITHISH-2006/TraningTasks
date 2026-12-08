package day12.set3.hospital;

public class EmergencyVisit extends Visit {

    private final double baseFee;
    private final double surchargeRate;

    public EmergencyVisit(String visitId, Patient patient, Doctor doctor,
                          double baseFee, double surchargeRate) {
        super(visitId, patient, doctor, VisitType.EMERGENCY);
        this.baseFee = baseFee;
        this.surchargeRate = surchargeRate;
    }

    @Override
    public double calculateBill() {
        return baseFee * (1 + surchargeRate);
    }

    @Override
    public String description() {
        return "Emergency care with " + (int) (surchargeRate * 100) + "% surcharge";
    }
}
