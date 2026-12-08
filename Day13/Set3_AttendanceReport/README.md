# Day 13 Set 3 - Attendance Report Generator

**Scenario:** A training department prints batch attendance reports and requires
accurate comparison of learner records.

## Deliverables

- [`src/day13/set3/attendance/`](src/day13/set3/attendance/) - `Learner`, `Course`, `AttendanceRecord`, `AttendanceParser`, driver.
- [`output/console_output.txt`](output/console_output.txt) - aligned attendance report, malformed-line report, map-key and immutability demos.
- [`notes/string_immutability.md`](notes/string_immutability.md) - String/Builder/Buffer thread-safety note.

## Tasks covered

1. `Learner` and `Course` with `equals`/`hashCode`, used as `HashMap` keys.
2. Text report via the String API (`format`, `repeat`, `strip`, `substring`, `join`) with aligned columns and percentages.
3. `split` parsing of `L101|Asha|2024-03-01|P` with validation and malformed-line reporting.
4. Immutable `AttendanceRecord` record; defensive-copy evidence.
5. String vs `StringBuilder` vs `StringBuffer` with a thread-safety example.

## Run

```powershell
$set = "Day13\Set3_AttendanceReport"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day13.set3.attendance.AttendanceReportApp
```
