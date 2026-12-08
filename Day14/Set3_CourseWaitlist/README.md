# Day 14 Set 3 - Course Waitlist

**Scenario:** A training provider has limited seats per course and must manage a
waitlist fairly.

## Deliverables

- [`src/day14/set3/waitlist/`](src/day14/set3/waitlist/) - `Course` (+ `OnlineCourse`, `ClassroomCourse`), `Registration`, driver.
- [`output/console_output.txt`](output/console_output.txt) - de-duplication count, promotion order, roster sorts and utility demos.
- [`notes/comparable_vs_comparator.md`](notes/comparable_vs_comparator.md) - when to use each.

## Tasks covered

1. `PriorityQueue` promotes seniors first, then earlier registrations.
2. `HashSet` removes duplicate registrations and reports the count.
3. Roster sorted by course, score, name; `Comparable` vs `Comparator` compared.
4. `TreeSet` ordered by score; wildcard `List<? extends Course>` capacity sum.
5. `Arrays`/`Collections` utilities used in five places (`sort`, `binarySearch`, `reverse`, `unmodifiableList`, `Collections.sort`).

## Run

```powershell
$set = "Day14\Set3_CourseWaitlist"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day14.set3.waitlist.WaitlistApp
```
