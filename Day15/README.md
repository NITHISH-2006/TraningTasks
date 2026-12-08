# Day 15 - Java 8 Features

Topics: lambda expressions · functional interfaces · method references ·
`Optional` · `java.time` API.

All sets use the Java 25 standard library only and live under a package structure
(`day15.setN.<domain>`).

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_OrderValidation/` | `Predicate` rules, and/or/negate, Function/BiFunction/UnaryOperator, Optional, lambda refactor | `src/`, `output/console_output.txt`, `notes/null_handling_before_after.md` |
| 2 | `Set2_FeeDiscount/` | custom `@FunctionalInterface`, `andThen`/`compose`, method refs, Optional misuse | `src/`, `output/console_output.txt`, `notes/refactoring_note.md` |
| 3 | `Set3_InvoiceDueDate/` | `LocalDate`/`Period`/`ChronoUnit`, zones, working days, formatters, Supplier/Consumer/BiPredicate | `src/`, `output/console_output.txt`, `notes/time_api_note.md` |

Run one set from the repository root:

```powershell
$set = "Day15\Set1_OrderValidation"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day15.set1.order.OrderValidationApp
```

Requires JDK 17+ (verified with Temurin 25.0.5).
