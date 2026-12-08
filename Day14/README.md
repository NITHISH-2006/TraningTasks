# Day 14 - Collections Framework and Generics

Topics: `List`, `Set`, `Map`, `Queue` implementations · `Comparable` and
`Comparator` · iterators · wrapper classes · generics.

All sets use the Java 25 standard library only and live under a package structure
(`day14.setN.<domain>`).

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_SupportTicketQueue/` | `LinkedHashSet` de-dup, chained Comparators, `PriorityQueue`, `HashMap`/`TreeMap`, iterator removal | `src/`, `output/console_output.txt`, `notes/collections_notes.md` |
| 2 | `Set2_RetailInventory/` | SKU `HashMap`, Comparable/Comparator, `ArrayDeque` log, generic `Repository<T>`, autoboxing | `src/`, `output/console_output.txt`, `notes/collection_choices.md` |
| 3 | `Set3_CourseWaitlist/` | waitlist `PriorityQueue`, `HashSet` de-dup, `TreeSet`, wildcards, `Arrays`/`Collections` | `src/`, `output/console_output.txt`, `notes/comparable_vs_comparator.md` |

Run one set from the repository root:

```powershell
$set = "Day14\Set1_SupportTicketQueue"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day14.set1.ticket.TicketQueueApp
```

Requires JDK 17+ (verified with Temurin 25.0.5).
