package day12.set3.hospital;

public abstract class Visit {

    private final String visitId;
    private final Patient patient;
    private final Doctor doctor;
    private final VisitType type;

    protected Visit(String visitId, Patient patient, Doctor doctor, VisitType type) {
        if (visitId == null || !visitId.matches("VIS-\\d{4}")) {
            throw new IllegalArgumentException("Invalid visit id: " + visitId);
        }
        this.visitId = visitId;
        this.patient = patient;
        this.doctor = doctor;
        this.type = type;
    }

    public final String visitId() {
        return visitId;
    }

    public final Patient patient() {
        return patient;
    }

    public final Doctor doctor() {
        return doctor;
    }

    public final VisitType type() {
        return type;
    }

    public abstract double calculateBill();

    public final double calculateBill(double taxRate) {
        return calculateBill() * (1 + taxRate);
    }

    public abstract String description();
}
