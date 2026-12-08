# Test Design Table - Loan Rules (designed before writing tests)

## Rule cases

| # | Rule | Positive | Negative | Boundary | Edge |
|---|---|---|---|---|---|
| 1 | Age 21-60 | age 30 approves | age 20/61 rejected | 21 and 60 inclusive | age 0/100 pass validation but fail rule 1 |
| 2 | EMI <= 40% of income | EMI 9,470 vs 40,000 | EMI 90k vs 10k income | EMI exactly 40% (allowed) / just above (rejected) | EMI 0 not possible with positive amount |
| 3 | Credit band offered (not Poor) | score 600 Fair offered | score 599 Poor not offered | 600 / 599, 700/699, 780/779 | rate 0 path (zero-interest EMI branch) |
| 4 | Employment accepted | SALARIED/SELF_EMPLOYED/BUSINESS | UNEMPLOYED rejected | accepted set membership | lowercase "salaried" rejected (case-sensitive) |
| 5 | Existing EMI <= 30% income | 0 existing | 40,000 on 100,000 | exactly 30% allowed / above rejected | negative existing EMI is invalid input |
| 6 | All rules satisfied | full valid applicant | any single rule failing | all six true | order of rule evaluation (rule 1 checked first) |

## Input validation cases (assertThrows IllegalArgumentException)

| Field | Invalid values | Message |
|---|---|---|
| applicant | null | applicant is required |
| age | -1, 101 | age must be between 0 and 100 |
| monthlyIncome | 0 | monthly income must be positive |
| creditScore | 299, 901 | credit score out of range 300-900 |
| requestedAmount / termMonths | 0 | amount and term must be positive |
| existingEmi | -1 | existing EMI cannot be negative |

## Test-method plan

| Type | Technique | Example |
|---|---|---|
| Positive | `@Test` + `assertAll` | approved applicant (Product/rate/EMI together) |
| Negative | `@Test` | each of rules 1-5 |
| Boundary | `@ParameterizedTest @ValueSource` | credit-score bands 780/779/700/699/600/599 |
| Combination | `@ParameterizedTest @CsvSource` | score+term -> product+rate |
| Invalid input | `@ValueSource` / `assertAll(assertThrows...)` | ages -1/101, other bad fields |
| Skip | `@Disabled("manual review ...")` | affordability review needing bureau feed |
| Tags | `@Tag("smoke")`, `@Tag("regression")` | fast smoke subset vs full regression |

The design aims for one test per rule branch plus boundary pairs, which drives the
business package to 100% line/branch coverage.
