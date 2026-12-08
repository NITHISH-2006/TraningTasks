# Day 18 Set 1 - Loan Rules Test Suite

**Scenario:** A bank wants regression protection for the Day 11 loan-eligibility
rules.

## Deliverables

- [`src/main/java/day18/set1/loan/`](src/main/java/day18/set1/loan/) - `Applicant`, `CreditBand`, `LoanDecision`, testable `LoanAssessor`.
- [`src/test/java/day18/set1/loan/LoanAssessorTest.java`](src/test/java/day18/set1/loan/LoanAssessorTest.java) - JUnit 5 suite.
- [`notes/test_design_table.md`](notes/test_design_table.md) - test cases designed before coding tests.
- [`output/test_run.txt`](output/test_run.txt), [`output/coverage_summary.txt`](output/coverage_summary.txt), [`output/coverage.csv`](output/coverage.csv) - run + JaCoCo evidence.

## Tasks covered

1. Test-design table (positive/negative/boundary/edge) for the six rules before writing tests.
2. 23 JUnit 5 executions including `@ParameterizedTest` with `@CsvSource` and `@ValueSource`, plus `assertThrows`.
3. `@BeforeEach`/`@AfterEach`, `@DisplayName`, and `assertAll` groupings.
4. JaCoCo line/branch coverage of the business package at **100%** (gate `>= 0.90` passes); coverage caveats documented.
5. `@Tag("smoke")`/`@Tag("regression")` and one `@Disabled` test with a clear reason.

## Build, test & coverage

```powershell
$set = "Day18\Set1_LoanRuleTests"
mvn -f "$set\pom.xml" clean verify
# HTML report: target/site/jacoco/index.html
```
