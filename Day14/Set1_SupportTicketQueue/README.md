# Day 14 Set 1 - Support Ticket Queue

**Scenario:** A service desk receives tickets with priority and creation time and
must also remove duplicates raised by the same user.

## Deliverables

- [`src/day14/set1/ticket/`](src/day14/set1/ticket/) - `Priority`, `TicketCategory`, `Ticket`, driver.
- [`output/console_output.txt`](output/console_output.txt) - 30-ticket data and the output of every step.
- [`notes/collections_notes.md`](notes/collections_notes.md) - de-duplication, comparator, queue, map-order and iterator notes.

## Tasks covered

1. Duplicate tickets (same user + summary) removed with `LinkedHashSet`, earliest kept.
2. Sorted by priority desc, then creation time, then ticket number via `Comparator.comparing`/`thenComparing`.
3. `PriorityQueue` serves the highest-priority ticket first; ties handled.
4. Tickets per category (`HashMap`) and per user (`TreeMap`) with iteration-order explanation.
5. `Iterator` safe removal plus a caught `ConcurrentModificationException`.

## Run

```powershell
$set = "Day14\Set1_SupportTicketQueue"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day14.set1.ticket.TicketQueueApp
```
