# Day 18 - Testing and Test-Driven Quality

Topics: JUnit 5, assertions, parameterised tests, Mockito, coverage with JaCoCo,
defect reproduction/fix, and choosing what to automate.

Each set is a standalone Maven project (Java 21+ target, verified on JDK 25) with
JUnit 5.10.2, Mockito 5.11.0 where needed, and JaCoCo 0.8.16 with a line-coverage
gate.

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_LoanRuleTests/` | JUnit 5 assertions, `assertAll`, `assertThrows`, parameterised tests, `@Disabled`, JaCoCo | `src/test/.../LoanAssessorTest.java`, `output/test_run.txt`, `output/coverage_summary.txt`, `notes/test_design_table.md` |
| 2 | `Set2_BookingMockito/` | Mockito `@Mock`/`@InjectMocks`, `when`/`thenThrow`/`doThrow`, `verify`/`never`/`ArgumentCaptor`, Optional & stream tests | `src/test/.../BookingServiceTest.java`, `output/test_run.txt`, `output/coverage_summary.txt`, `notes/mockito_note.md` |
| 3 | `Set3_DiscountDefect/` | Reproduce defect with a failing test, fix, regression + parameterised matrix, `@BeforeAll`/`@AfterAll` | `src/`, `output/before_fix.txt`, `output/after_fix.txt`, `notes/bug_report.md`, `notes/test_strategy_note.md`, `notes/lifecycle_note.md` |

## Results at a glance

| Set | Tests | Layout |
|---|---|---|
| Set 1 Loan rules | 23 run, 1 skipped (`@Disabled`), 100% line/branch | - |
| Set 2 Booking + Mockito | 22 run, 0 skipped, 100% line/branch of `BookingService` | - |
| Set 3 Discount defect | 3 failed before fix, 11 pass after fix, 100% line/branch | - |

## Run one set

```powershell
$set = "Day18\Set1_LoanRuleTests"
mvn -f "$set\pom.xml" clean verify
# HTML coverage report: $set\target\site\jacoco\index.html
```

To reproduce the Set 3 defect, run the suite on the buggy version captured in
`output/before_fix.txt`; the fixed version is the current source.

## Why these sources are safe to commit

`target/` is ignored; only `src/`, `pom.xml`, `notes/`, `output/` and `README.md`
are tracked, so coverage evidence (`output/coverage.csv`, `output/test_run.txt`)
travels with the solution while build artifacts do not.
