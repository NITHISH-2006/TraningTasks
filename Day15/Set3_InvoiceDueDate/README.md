# Day 15 Set 3 - Invoice Due-Date Calculator

**Scenario:** A global billing team calculates due dates and overdue days for
customers in different time zones.

## Deliverables

- [`src/day15/set3/duedate/`](src/day15/set3/duedate/) - `Invoice`, `DueDateCalculator`, driver.
- [`output/console_output.txt`](output/console_output.txt) - due dates, overdue days, five working-day boundary cases, time zones, formatting and functional demos.
- [`notes/time_api_note.md`](notes/time_api_note.md) - `java.time` reference.

## Tasks covered

1. `LocalDate`/`Period`/`ChronoUnit` for due date (+30 days) and overdue days.
2. UTC / Asia/Kolkata / America/New_York conversion with `ZonedDateTime`; Instant vs LocalDateTime.
3. `nextWorkingDay` skipping weekends and a holiday list.
4. `DateTimeFormatter` with two patterns and parse-exception handling.
5. `Supplier`, `Consumer`, `BiPredicate` and a Comparator lambda to sort overdue invoices.

## Run

```powershell
$set = "Day15\Set3_InvoiceDueDate"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day15.set3.duedate.DueDateApp
```
