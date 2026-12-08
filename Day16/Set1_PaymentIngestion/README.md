# Day 16 Set 1 - Payment File Ingestion

**Scenario:** A payment operations team loads a daily settlement file; bad rows
must be reported, not crash the job.

## Deliverables

- [`src/day16/set1/payment/`](src/day16/set1/payment/) - record types, the `PaymentException` hierarchy, `InvalidAmountException`, `LineSource`, `AuditWriter`, driver.
- [`data/settlements.csv`](data/settlements.csv) - 200-row generated input (created on first run).
- [`output/error_summary.txt`](output/error_summary.txt) and [`output/audit.log`](output/audit.log) - failure report and audit trail.
- [`output/console_output.txt`](output/console_output.txt) - counts, aggregation and closing order.
- [`notes/exception_handling_note.md`](notes/exception_handling_note.md) - hierarchy, catch order, anti-patterns.

## Tasks covered

1. CSV of 200 rows; `NumberFormatException` handled and wrapped in a custom checked `InvalidAmountException` with the cause chained.
2. `try-with-resources` with `BufferedReader` and an `AutoCloseable` audit writer; closing order shown.
3. `PaymentException` -> `ValidationException`/`ReconciliationException` hierarchy with correct catch order.
4. Two anti-patterns (swallowed exception, broad `catch (Exception)`) removed and explained.
5. Streams (`groupingBy` + `counting`/`summingDouble`) for failures per error type and amount per mode.

## Run

```powershell
$set = "Day16\Set1_PaymentIngestion"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day16.set1.payment.PaymentIngestionApp "$set"
```
