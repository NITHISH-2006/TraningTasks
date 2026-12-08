# Day 18 Set 3 - Defect Reproduction and Fix

**Scenario:** A bug report says coupon holders who are also loyalty members are
over-discounted. Reproduce it with a failing test, fix it, and choose the right
tests for what should and should not be automated.

## Deliverables

- [`src/main/java/day18/set3/discount/DiscountService.java`](src/main/java/day18/set3/discount/DiscountService.java) - fixed pricing logic.
- [`src/test/java/day18/set3/discount/DiscountServiceTest.java`](src/test/java/day18/set3/discount/DiscountServiceTest.java) - regression + parameterised matrix + validation.
- [`src/test/java/day18/set3/discount/DiscountServiceLifecycleTest.java`](src/test/java/day18/set3/discount/DiscountServiceLifecycleTest.java) - `@BeforeAll`/`@AfterAll` shared resource.
- [`notes/bug_report.md`](notes/bug_report.md) - expected vs actual, root cause, fix.
- [`notes/test_strategy_note.md`](notes/test_strategy_note.md) - automated vs manual/exploratory, where performance fits.
- [`notes/lifecycle_note.md`](notes/lifecycle_note.md) - JUnit lifecycle annotations.
- Evidence: [`output/before_fix.txt`](output/before_fix.txt) (3 failures), [`output/after_fix.txt`](output/after_fix.txt) (all pass), [`output/coverage_summary.txt`](output/coverage_summary.txt), [`output/coverage.csv`](output/coverage.csv).

## Rules under test

- Rule 1: coupon = 10%, loyalty = 5%, combined = 15% (no double counting).
- Rule 2: total discount is capped at 20% (an optional extra percent is added before the cap).
- Rule 3: price must be positive; extra percent must be 0..100.

## Defect #142 (reproduced then fixed)

Buggy code added the loyalty 5% twice when both flags were set, giving
`1000.00 -> 800.00` instead of `850.00`. `couponAndLoyaltyDoNotDoubleCount` fails
before the fix and passes after it.

## Build, test & coverage

```powershell
$set = "Day18\Set3_DiscountDefect"
mvn -f "$set\pom.xml" clean verify
# HTML report: target/site/jacoco/index.html
```

Result after fix: **11 tests, 0 failures, 100% line/branch coverage**, coverage
gate (LINE >= 0.85) passed.
