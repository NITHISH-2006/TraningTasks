# Day 15 Set 2 - Fee and Discount Engine

**Scenario:** A school-management product calculates fees with early-bird,
sibling and scholarship discounts.

## Deliverables

- [`src/day15/set2/fee/`](src/day15/set2/fee/) - `FeeAccount`, `DiscountRule`, `DiscountRules`, `LegacyFeeCalculator`, `FeeCalculator`, driver.
- [`output/console_output.txt`](output/console_output.txt) - per-rule discounts, legacy vs refactored comparison, composition order and method references.
- [`notes/refactoring_note.md`](notes/refactoring_note.md) - refactoring comparison and Optional guidance.

## Tasks covered

1. Custom `@FunctionalInterface DiscountRule` with default methods; three discount types.
2. Discounts chained with `andThen`; `Function.andThen` vs `compose` order verified.
3. Procedural class refactored into lambdas/method references/Optional with identical behaviour.
4. All four method-reference kinds in one example.
5. `Optional` misuse (field/parameter/`isPresent`+`get`) shown and corrected.

## Run

```powershell
$set = "Day15\Set2_FeeDiscount"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day15.set2.fee.FeeDiscountApp
```
