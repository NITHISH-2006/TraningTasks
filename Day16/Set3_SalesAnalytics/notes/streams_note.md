# Stream API Note - Day 16 Set 3

## Aggregation recipes

| Question | Collector |
|---|---|
| count per status | `groupingBy(Order::status, counting())` |
| completed vs rest | `partitioningBy(predicate, counting())` |
| revenue per category, sorted | `groupingBy(Order::category, TreeMap::new, summingDouble(...))` |
| 2D region -> category | `groupingBy(region, TreeMap::new, groupingBy(category, TreeMap::new, summingDouble(...)))` |
| top-N products | `groupingBy(product, summingDouble(...))` then `entrySet().stream().sorted(comparingByValue().reversed()).limit(n)` |
| average per region | `groupingBy(region, TreeMap::new, averagingDouble(...))` |

## `LinkedHashMap` vs `TreeMap` for report maps

- `groupingBy` defaults to a `HashMap` (unordered).
- Supplying `TreeMap::new` sorts keys (region, category) for stable reports.
- `LinkedHashMap` keeps **insertion** order - good when you want source order but
  not alphabetical sorting.

## Single pass

`groupingBy`/`partitioningBy` traverse the source once and bucket as they go - do
not re-stream the same data per question. `Collectors.teeing` combines two
downstream collectors in one traversal:

```java
completed.stream().collect(Collectors.teeing(
        Collectors.counting(),
        Collectors.summingDouble(Order::amount),
        (count, sum) -> new Object[]{count, sum}));
```

## Custom collector via `Collector.of`

```java
Collector.of(supplier, accumulator, combiner, finisher)
```

`summaryCollector()` accumulates `{count, sum, min, max}` in a `double[]` in one
pass, then the finisher builds a `Summary` record. The **combiner** makes it
parallel-safe (used when the stream splits work). This replaces separate
count/sum/min/max passes.

## Why `forEach` + shared mutable state is unsafe

```java
List<String> unsafe = new ArrayList<>();
orders.parallelStream().forEach(o -> unsafe.add(o.orderId())); // RACE
```

`ArrayList.add` is not thread-safe, so concurrent updates lose elements (the run
dropped ~1000 of 10000). The fix is `collect(Collectors.toList())` (or a
concurrent collector), which gives each thread its own partial result and merges
safely.
