package day18.set1.loan;

public record Applicant(
        String id,
        int age,
        double monthlyIncome,
        int creditScore,
        String employmentType,
        double existingEmi,
        double requestedAmount,
        int termMonths) {
}
