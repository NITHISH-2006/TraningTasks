package day18.set1.loan;

public record LoanDecision(
        String applicantId,
        String status,
        String reason,
        double emi,
        double interestRatePct,
        String product) {
}
