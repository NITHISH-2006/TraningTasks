# Day 16 Set 2 - Log Analytics Pipeline

**Scenario:** A platform team aggregates ~500 application log lines with mixed
formats and some corrupted entries.

## Deliverables

- [`src/day16/set2/log/`](src/day16/set2/log/) - `Severity`, `LogEntry`, layered exceptions, `Transformer`, driver.
- [`data/app.log`](data/app.log) - 500 generated lines (created on first run).
- [`output/console_output.txt`](output/console_output.txt) - stage counts, arithmetic guard, stream stats, timing, retry.
- [`notes/log_pipeline_note.md`](notes/log_pipeline_note.md) - pipeline and design notes.

## Tasks covered

1. Mixed-format parsing with per-line resilience; blank and malformed lines skipped, batch continues; custom checked `LogParseException`.
2. `ArithmeticException` on integer division by zero caught, then a safe guarded rate.
3. Staged read -> parse -> validate -> store with dedicated exceptions per stage.
4. Generic retry helper over a throwing `Transformer` functional interface.
5. Parallel stream aggregation (severity counts + average response) timed against sequential with `System.nanoTime`.

## Run

```powershell
$set = "Day16\Set2_LogAnalytics"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day16.set2.log.LogAnalyticsApp "$set"
```
