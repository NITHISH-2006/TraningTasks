# Day 16 - Exceptions & Stream API

Topics: checked/unchecked exceptions · custom exception hierarchies ·
try-with-resources · retry helpers · Stream aggregation · custom collectors ·
parallel streams.

All sets use the Java 25 standard library only and live under a package structure
(`day16.setN.<domain>`).

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_PaymentIngestion/` | exception hierarchy, cause chaining, try-with-resources close order, anti-pattern removal, `groupingBy` summaries | `src/`, `data/`, `output/`, `notes/exception_handling_note.md` |
| 2 | `Set2_LogAnalytics/` | per-line resilience, layered stage exceptions, `ArithmeticException` guard, throwing `Transformer` retry, parallel aggregation timing | `src/`, `data/`, `output/`, `notes/log_pipeline_note.md` |
| 3 | `Set3_SalesAnalytics/` | grouping/partitioning, top-N, 2D grouping, custom `Collector.of`, `teeing`, parallel `forEach` race | `src/`, `data/`, `output/`, `notes/streams_note.md` |

Run one set from the repository root (each needs its folder path as the base dir
so generated `data/` and `output/` land inside the set):

```powershell
$set = "Day16\Set1_PaymentIngestion"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day16.set1.payment.PaymentIngestionApp "$set"
```

Requires JDK 17+ (verified with Temurin 25.0.5).
