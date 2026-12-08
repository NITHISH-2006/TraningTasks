# Collections Notes - Day 14 Set 1

## De-duplication: `LinkedHashSet`

`Ticket.equals`/`hashCode` use **user + summary**, so the set treats two tickets
with the same user and summary as duplicates. Input is sorted by `createdAt`
before insertion, so `LinkedHashSet` keeps the **first (earliest)** ticket and
drops later copies, while preserving insertion order.

## Sorting: `Comparator.comparing(...).thenComparing(...)`

```java
Comparator.comparing(Ticket::priority).reversed()   // CRITICAL -> LOW
        .thenComparing(Ticket::createdAt)           // earlier first on a tie
        .thenComparing(Ticket::ticketNumber);       // deterministic final tie-break
```

Chaining gives a total order: priority, then age, then ticket number.

## Work queue: `PriorityQueue`

`PriorityQueue` is a binary heap whose `poll()` returns the least element by the
comparator. Reusing the comparator above (priority reversed) means the **head is
the most urgent ticket**. Ties are resolved by the same comparator's later keys,
so no extra bookkeeping is needed.

## HashMap vs TreeMap

- `HashMap` (category counts): iteration order is **unspecified** and depends on
  hashing; it is the fastest for lookups/inserts.
- `TreeMap` (user counts): keeps keys **sorted** by natural order (alphabetical
  user names), at the cost of O(log n) operations.

## Safe removal: Iterator

Only `Iterator.remove()` may structurally modify a collection while iterating.
A `for-each` loop hides the iterator, so calling `list.remove(x)` inside it makes
the next `next()` detect a modification and throw
`ConcurrentModificationException` - demonstrated and caught in the run.
