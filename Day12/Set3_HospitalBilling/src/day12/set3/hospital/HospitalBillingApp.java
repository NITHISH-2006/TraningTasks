package day12.set3.hospital;

import java.util.Locale;

public class HospitalBillingApp {

    public static void main(String[] args) {
        Doctor cardio = new Doctor("DOC-01", "Dr. Rao", "Cardiology");
        Doctor ortho = new Doctor("DOC-02", "Dr. Iyer", "Orthopaedics");
        Doctor general = new Doctor("DOC-03", "Dr. Bose", "General Medicine");

        Visit[] visits = {
                new OutPatientVisit("VIS-1001", new Patient("PAT-01", "Asha"), general, 500, 320),
                new InPatientVisit("VIS-1002", new Patient("PAT-02", "Rahul"), cardio, 3200, 4, 6000),
                new EmergencyVisit("VIS-1003", new Patient("PAT-03", "Neha"), general, 4500, 0.25),
                new OutPatientVisit("VIS-1004", new Patient("PAT-04", "Vikram"), ortho, 700, 540),
                new InPatientVisit("VIS-1005", new Patient("PAT-05", "Sara"), ortho, 2800, 3, 4500)
        };

        System.out.println("DAY 12 SET 3 - HOSPITAL BILLING MODEL");
        System.out.println("One polymorphic loop over Visit[]; overloaded calculateBill(double taxRate)");
        System.out.printf(Locale.US, "%-9s %-9s %-12s %-16s %12s %12s%n",
                "VISIT", "PATIENT", "TYPE", "DETAIL", "BILL", "BILL+5%");
        System.out.println("-".repeat(80));

        double total = 0;
        for (Visit visit : visits) {
            double bill = visit.calculateBill();
            total += bill;
            System.out.printf(Locale.US, "%-9s %-9s %-12s %-16s %12.2f %12.2f%n",
                    visit.visitId(), visit.patient().name(), visit.type(),
                    visit.description(), bill, visit.calculateBill(0.05));
        }
        System.out.printf(Locale.US, "%-51s %12.2f%n", "Total billed", total);

        System.out.println();
        System.out.println("Department-wise monthly revenue (2D array, months Jan-Jun)");
        String[] departments = {"Cardiology", "Orthopaedics", "General"};
        double[][] revenue = {
                {52000, 48000, 61000, 58000, 63000, 60000},
                {31000, 35000, 33000, 37000, 36000, 39000},
                {22000, 25000, 24000, 26000, 27000, 28000}
        };
        System.out.printf(Locale.US, "%-14s %12s%n", "DEPARTMENT", "TOTAL");
        double grand = 0;
        for (int r = 0; r < revenue.length; r++) {
            double rowTotal = 0;
            for (int c = 0; c < revenue[r].length; c++) {
                rowTotal += revenue[r][c];
            }
            grand += rowTotal;
            System.out.printf(Locale.US, "%-14s %12.2f%n", departments[r], rowTotal);
        }
        System.out.printf(Locale.US, "%-14s %12.2f%n", "ALL", grand);

        System.out.println();
        System.out.println("Composition: Patient and Doctor are HAS-A parts of Visit,");
        System.out.println("not subclasses - a patient is not a kind of visit.");
    }
}
