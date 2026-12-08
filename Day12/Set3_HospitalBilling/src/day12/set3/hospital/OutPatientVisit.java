package day12.set3.hospital;

public class OutPatientVisit extends Visit {

    private final double consultationFee;
    private final double medicineCost;

    public OutPatientVisit(String visitId, Patient patient, Doctor doctor,
                           double consultationFee, double medicineCost) {
        super(visitId, patient, doctor, VisitType.OUTPATIENT);
        this.consultationFee = consultationFee;
        this.medicineCost = medicineCost;
    }

    @Override
    public double calculateBill() {
        return consultationFee + medicineCost;
    }

    @Override
    public String description() {
        return "Outpatient + medicines";
    }
}
