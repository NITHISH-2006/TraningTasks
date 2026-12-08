package day18.set1.loan;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Day 18 Set 1 - Loan eligibility rules")
@Tag("regression")
class LoanAssessorTest {

    private LoanAssessor assessor;
    private Applicant valid;

    @BeforeEach
    void setUp() {
        assessor = new LoanAssessor();
        valid = new Applicant("A001", 30, 100_000, 800, "SALARIED", 0, 300_000, 36);
    }

    @AfterEach
    void tearDown() {
        assessor = null;
        valid = null;
    }

    @Test
    @Tag("smoke")
    @DisplayName("valid applicant is approved with Prime Personal terms")
    void approvesValidApplicant() {
        LoanDecision decision = assessor.assess(valid);
        assertAll(
                () -> assertEquals("APPROVED", decision.status()),
                () -> assertEquals("Rule 6: all rules satisfied", decision.reason()),
                () -> assertEquals("Prime Personal", decision.product()),
                () -> assertEquals(8.50, decision.interestRatePct(), 0.001),
                () -> assertTrue(decision.emi() > 0));
    }

    @Test
    @DisplayName("Rule 1 rejects age below 21")
    void rejectsAgeBelow21() {
        LoanDecision decision = assessor.assess(
                new Applicant("A002", 20, 100_000, 800, "SALARIED", 0, 300_000, 36));
        assertEquals("REJECTED", decision.status());
        assertEquals("Rule 1: age outside 21-60", decision.reason());
    }

    @Test
    @DisplayName("Rule 1 rejects age above 60")
    void rejectsAgeAbove60() {
        LoanDecision decision = assessor.assess(
                new Applicant("A003", 61, 100_000, 800, "SALARIED", 0, 300_000, 36));
        assertEquals("REJECTED", decision.status());
        assertEquals("Rule 1: age outside 21-60", decision.reason());
    }

    @Test
    @DisplayName("Rule 2 rejects EMI above 40% of income")
    void rejectsEmiAbove40Percent() {
        LoanDecision decision = assessor.assess(
                new Applicant("A004", 30, 10_000, 800, "SALARIED", 0, 1_000_000, 12));
        assertAll(
                () -> assertEquals("REJECTED", decision.status()),
                () -> assertEquals("Rule 2: EMI above 40% income", decision.reason()),
                () -> assertTrue(decision.emi() > 10_000 * 0.40));
    }

    @Test
    @DisplayName("Rule 3 rejects the Poor credit band (not offered)")
    void rejectsPoorCreditBand() {
        LoanDecision decision = assessor.assess(
                new Applicant("A005", 30, 100_000, 550, "SALARIED", 0, 12_000, 12));
        assertAll(
                () -> assertEquals("REJECTED", decision.status()),
                () -> assertEquals("Rule 3: credit band not eligible", decision.reason()),
                () -> assertEquals("Not Offered", decision.product()),
                () -> assertEquals(0.0, decision.interestRatePct(), 0.001));
    }

    @Test
    @DisplayName("Rule 4 rejects an unsupported employment type")
    void rejectsUnsupportedEmployment() {
        LoanDecision decision = assessor.assess(
                new Applicant("A006", 30, 100_000, 800, "UNEMPLOYED", 0, 100_000, 12));
        assertEquals("Rule 4: employment type not accepted", decision.reason());
    }

    @Test
    @DisplayName("Rule 5 rejects existing loans above 30% of income")
    void rejectsExistingEmiAbove30Percent() {
        LoanDecision decision = assessor.assess(
                new Applicant("A007", 30, 100_000, 800, "SALARIED", 40_000, 100_000, 12));
        assertEquals("Rule 5: existing loans above 30% income", decision.reason());
    }

    @ParameterizedTest(name = "credit band score {0} maps to {1}")
    @ValueSource(ints = {780, 779, 700, 699, 600, 599})
    @DisplayName("credit score boundaries map to the right band")
    void creditScoreBoundaries(int score) {
        String expected = expectedBand(score);
        assertEquals(expected, CreditBand.fromScore(score).getClass().getSimpleName());
    }

    @ParameterizedTest(name = "score {0} term {1} -> {2} @ {3}%")
    @CsvSource({
            "800, 36, Prime Personal,     8.50",
            "720, 36, Standard Personal, 10.25",
            "720, 60, Extended Personal, 11.00",
            "650, 24, Care Personal,     13.50",
            "650, 48, Care Extended,     14.25"
    })
    @DisplayName("term selection covers every credit-band product")
    void productForBandAndTerm(int score, int term, String product, double rate) {
        LoanDecision decision = assessor.assess(
                new Applicant("A100", 30, 300_000, score, "SALARIED", 0, 300_000, term));
        assertAll(
                () -> assertEquals("APPROVED", decision.status()),
                () -> assertEquals(product, decision.product()),
                () -> assertEquals(rate, decision.interestRatePct(), 0.001));
    }

    @ParameterizedTest(name = "invalid age {0} throws")
    @ValueSource(ints = {-1, 101})
    @DisplayName("ages outside the sanity range are rejected as invalid input")
    void invalidAgeThrows(int age) {
        Applicant applicant = new Applicant("A200", age, 100_000, 800, "SALARIED", 0, 300_000, 36);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> assessor.assess(applicant));
        assertEquals("age must be between 0 and 100", ex.getMessage());
    }

    @Test
    @DisplayName("all other invalid inputs throw IllegalArgumentException")
    void invalidFieldsThrow() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(
                        new Applicant("X1", 30, 0, 800, "SALARIED", 0, 300_000, 36))),
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(
                        new Applicant("X2", 30, 100_000, 299, "SALARIED", 0, 300_000, 36))),
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(
                        new Applicant("X3", 30, 100_000, 901, "SALARIED", 0, 300_000, 36))),
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(
                        new Applicant("X4", 30, 100_000, 800, "SALARIED", 0, 0, 36))),
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(
                        new Applicant("X5", 30, 100_000, 800, "SALARIED", 0, 300_000, 0))),
                () -> assertThrows(IllegalArgumentException.class, () -> assessor.assess(
                        new Applicant("X6", 30, 100_000, 800, "SALARIED", -1, 300_000, 36))));
    }

    @Test
    @DisplayName("records expose value semantics")
    void recordSemantics() {
        Applicant copy = new Applicant("A001", 30, 100_000, 800, "SALARIED", 0, 300_000, 36);
        assertAll(
                () -> assertEquals(valid, copy),
                () -> assertEquals(valid.hashCode(), copy.hashCode()),
                () -> assertTrue(valid.toString().contains("A001")));
    }

    @Test
    @Disabled("Manual review: real-world affordability checks need a credit bureau feed")
    @DisplayName("manual affordability review (not automated)")
    void manualAffordabilityReview() {
        throw new AssertionError("should not run");
    }

    private static String expectedBand(int score) {
        if (score >= 780) {
            return "Excellent";
        }
        if (score >= 700) {
            return "Good";
        }
        if (score >= 600) {
            return "Fair";
        }
        return "Poor";
    }
}
