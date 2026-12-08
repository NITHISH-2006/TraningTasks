# Day 13 - Interfaces, Static and Final, String API and Object Class

Topics: interface types · `static` and `final` · String constant pool ·
`StringBuilder` and `StringBuffer` · `equals`, `hashCode` and `toString` ·
records and text blocks.

All sets use the Java 25 standard library only and live under a package structure
(`day13.setN.<domain>`).

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_CustomerDedup/` | equals/hashCode on normalised email, record comparison, string cleaning, default/static/marker/functional interfaces | `src/`, `output/console_output.txt`, `notes/equals_hashcode_contract.md` |
| 2 | `Set2_InvoiceFormatter/` | concat vs builder vs buffer timing, `String.format`, text blocks, static/final, `instanceof` patterns | `src/`, `output/console_output.txt`, `notes/timing_note.md` |
| 3 | `Set3_AttendanceReport/` | map keys, String API report, split parsing, immutable record, String vs Builder vs Buffer | `src/`, `output/console_output.txt`, `notes/string_immutability.md` |

Run one set from the repository root:

```powershell
$set = "Day13\Set1_CustomerDedup"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day13.set1.crm.CustomerDedupApp
```

Requires JDK 17+ (verified with Temurin 25.0.5).
