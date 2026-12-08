# Comparable vs Comparator - Day 14 Set 3

## Comparable (natural order)

`Registration implements Comparable<Registration>` with `compareTo` ordering by
**course code, then learner name**. This is the single intrinsic order and lets
`Collections.sort(list)` and `Arrays.sort(...)` work without an extra argument.
Use Comparable when there is one obvious, stable ordering for the type.

## Comparator (many orderings)

Alternative orders are provided as `Comparator` lambdas so the class stays
unchanged:

- **Promotion / waitlist:** seniors first, then earliest registration:
  ```java
  Comparator.comparing(Registration::senior).reversed()
          .thenComparingLong(Registration::sequence)
  ```
- **Final roster:** course, then score descending, then name:
  ```java
  Comparator.comparing(Registration::courseCode)
          .thenComparing(Registration::score, Comparator.reverseOrder())
          .thenComparing(Registration::learner)
  ```
- **TreeSet by score:** score descending, then name.

Use a Comparator when you need several report-specific orders, when you cannot
edit the class, or when the order is context-dependent. It also keeps the domain
class free of presentation concerns.

## Wildcard method

```java
private static int totalCapacity(List<? extends Course> courses)
```

`? extends Course` accepts a `List<Course>`, `List<OnlineCourse>` or
`List<ClassroomCourse>` and only reads (never adds) courses, which is exactly the
"producer extends" rule.

## Utilities used

`Arrays.sort`, `Arrays.binarySearch`, `Collections.reverse`,
`Collections.unmodifiableList` and `Collections.sort` - five usages, covering
sorting, searching, reversing, immutability and natural-order sorting.
