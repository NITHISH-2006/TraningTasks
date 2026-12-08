package day18.set1.loan;

import java.util.Set;

public class LoanAssessor {

    private static final Set<String> ALLOWED_EMPLOYMENT = Set.of("SALARIED", "SELF_EMPLOYED", "BUSINESS");

    public LoanDecision assess(Applicant applicant) {
        validate(applicant);

        CreditBand band = CreditBand.fromScore(applicant.creditScore());
        LoanTerms terms = termsFor(band, applicant.termMonths());
        double emi = monthlyEmi(applicant.requestedAmount(), terms.interestRatePct(), applicant.termMonths());

        if (applicant.age() < 21 || applicant.age() > 60) {
            return decision(applicant, "REJECTED", "Rule 1: age outside 21-60", emi, terms);
        }
        if (emi > applicant.monthlyIncome() * 0.40) {
            return decision(applicant, "REJECTED", "Rule 2: EMI above 40% income", emi, terms);
        }
        if (terms.interestRatePct() <= 0) {
            return decision(applicant, "REJECTED", "Rule 3: credit band not eligible", emi, terms);
        }
        if (!ALLOWED_EMPLOYMENT.contains(applicant.employmentType())) {
            return decision(applicant, "REJECTED", "Rule 4: employment type not accepted", emi, terms);
        }
        if (applicant.existingEmi() > applicant.monthlyIncome() * 0.30) {
            return decision(applicant, "REJECTED", "Rule 5: existing loans above 30% income", emi, terms);
        }
        return decision(applicant, "APPROVED", "Rule 6: all rules satisfied", emi, terms);
    }

    private void validate(Applicant applicant) {
        if (applicant == null) {
            throw new IllegalArgumentException("applicant is required");
        }
        if (applicant.age() < 0 || applicant.age() > 100) {
            throw new IllegalArgumentException("age must be between 0 and 100");
        }
        if (applicant.monthlyIncome() <= 0) {
            throw new IllegalArgumentException("monthly income must be positive");
        }
        if (applicant.creditScore() < 300 || applicant.creditScore() > 900) {
            throw new IllegalArgumentException("credit score out of range 300-900");
        }
        if (applicant.requestedAmount() <= 0 || applicant.termMonths() <= 0) {
            throw new IllegalArgumentException("amount and term must be positive");
        }
        if (applicant.existingEmi() < 0) {
            throw new IllegalArgumentException("existing EMI cannot be negative");
        }
    }

    private LoanTerms termsFor(CreditBand band, int termMonths) {
        return switch (band) {
            case CreditBand.Excellent excellent -> new LoanTerms(8.50, "Prime Personal");
            case CreditBand.Good good when termMonths <= 36 -> new LoanTerms(10.25, "Standard Personal");
            case CreditBand.Good good -> new LoanTerms(11.00, "Extended Personal");
            case CreditBand.Fair fair when termMonths <= 24 -> new LoanTerms(13.50, "Care Personal");
            case CreditBand.Fair fair -> new LoanTerms(14.25, "Care Extended");
            case CreditBand.Poor poor -> new LoanTerms(0.00, "Not Offered");
        };
    }

    private double monthlyEmi(double principal, double annualRatePct, int termMonths) {
        double monthlyRate = annualRatePct / 1200.0;
        if (monthlyRate == 0) {
            return principal / termMonths;
        }
        double factor = Math.pow(1 + monthlyRate, termMonths);
        return principal * monthlyRate * factor / (factor - 1);
    }

    private LoanDecision decision(Applicant applicant, String status, String reason,
                                  double emi, LoanTerms terms) {
        return new LoanDecision(applicant.id(), status, reason, emi,
                terms.interestRatePct(), terms.product());
    }

    private record LoanTerms(double interestRatePct, String product) {
    }
}
