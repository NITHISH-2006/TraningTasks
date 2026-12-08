# java.time API Note - Day 15 Set 3

## Date calculations

- `invoiceDate.plusDays(30)` gives the due date; `invoiceDate.minusDays` for the
  reverse.
- `ChronoUnit.DAYS.between(dueDate, today)` gives a raw day count; negative means
  "not yet due", so `overdueDays` clamps to `Math.max(0, days)`.
- `Period.between(invoiceDate, today)` expresses the same span as years/months/
  days for display.

## Instant vs LocalDateTime vs ZonedDateTime

| Type | Holds | Use |
|---|---|---|
| `Instant` | a point on the UTC timeline | timestamps, storage, cross-system events |
| `LocalDateTime` | date + time, **no zone** | local wall-clock values (ambiguous globally) |
| `ZonedDateTime` | date + time + zone/offset | showing the same instant in a region |

`Instant.parse("2024-03-15T12:00:00Z").atZone(ZoneId.of("Asia/Kolkata"))` renders
17:30 (+05:30) and the same instant in `America/New_York` renders 08:00 (-04:00
during daylight saving), so one instant maps to three local times.

## Next working day

`nextWorkingDay` advances one day at a time, skipping `SATURDAY`/`SUNDAY` and any
date in the supplied holiday set. It handles weekend starts, holidays and month
boundaries (e.g. Fri 29 Mar + holiday Mon 1 Apr -> Tue 2 Apr).

## Formatting

`DateTimeFormatter.ofPattern("dd-MM-yyyy")` for storage-style strings and
`"dd MMM yyyy"` for display. `LocalDate.parse` throws
`DateTimeParseException` on malformed input; the program catches it and reports
the offending input.

## Functional interfaces

- `Supplier<LocalDate> businessToday = () -> TODAY;` lazily supplies the date.
- `Consumer<Invoice> printer = ...` performs the printing side effect.
- `BiPredicate<Invoice, LocalDate> isOverdue = (inv, day) -> inv.dueDate().isBefore(day);`
  combines an invoice and a date into a boolean.
- A `Comparator` lambda sorts overdue invoices by due date (oldest first).
