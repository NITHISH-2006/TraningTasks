# Day 15 Set 1 - Order Validation Rules

**Scenario:** An e-commerce platform wants validation rules that can be combined
and reused for different order types.

## Deliverables

- [`src/day15/set1/order/`](src/day15/set1/order/) - `Order` record, `OrderRules` (`Predicate<Order>` rules), driver.
- [`output/console_output.txt`](output/console_output.txt) - rule results for ten orders, combinations, totals and Optional usage.
- [`notes/null_handling_before_after.md`](notes/null_handling_before_after.md) - before/after of null handling.

## Tasks covered

1. Five rules as `Predicate<Order>` (amount, pincode, stock, coupon, payment mode).
2. Combined with `and`, `or`, `negate`; applied to ten orders with `stream().filter`.
3. `Function`, `BiFunction` and `UnaryOperator` compute the payable amount and tax.
4. `Optional` replaces null; `findOrderById` consumed with `map`, `orElse`, `orElseThrow`.
5. Anonymous inner class rewritten as a lambda; effectively-final capture explained.

## Run

```powershell
$set = "Day15\Set1_OrderValidation"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day15.set1.order.OrderValidationApp
```
