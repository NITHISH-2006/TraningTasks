package day12.set3.hospital;

public class InPatientVisit extends Visit {

    private final double perDayCharge;
    private final int days;
    private final double roomCharge;

    public InPatientVisit(String visitId, Patient patient, Doctor doctor,
                          double perDayCharge, int days, double roomCharge) {
        super(visitId, patient, doctor, VisitType.INPATIENT);
        this.perDayCharge = perDayCharge;
        this.days = days;
        this.roomCharge = roomCharge;
    }

    @Override
    public double calculateBill() {
        return perDayCharge * days + roomCharge;
    }

    @Override
    public String description() {
        return "Inpatient stay of " + days + " day(s)";
    }
}
