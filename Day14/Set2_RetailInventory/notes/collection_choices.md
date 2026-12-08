# Collection Choices - Day 14 Set 2

| Requirement | Collection | Why |
|---|---|---|
| Inventory keyed by SKU, fast lookup/update/remove | `HashMap<String, Product>` | O(1) average access by the unique SKU key. |
| Natural ordering of products | `Comparable<Product>` | Defines the single "default" order: category, then name. |
| Alternative report orders | `Comparator` | `stockOrder` (category, stock desc, name) and price order keep ordering logic outside `Product`. |
| Recent-activity log of the last 10 movements | `ArrayDeque` | O(1) `addFirst`/`removeLast`, no resizing cost at the ends; used here as a bounded deque. |
| Reusable storage for many entity types | `Repository<T extends Identifiable>` | Bounded generic shares one implementation for Product and Supplier. |

## Comparable vs Comparator

- **Comparable** (implemented by `Product`): one intrinsic, always-available
  ordering. Good when there is an obvious default.
- **Comparator**: many external orderings without touching the class. Use it for
  report-specific sorts (by stock, by price) and to keep `Product` stable.

## ArrayDeque as a bounded log

`addFirst` pushes the newest movement to the front; once the size exceeds 10,
`removeLast` evicts the oldest. Iteration is newest-first.

## Autoboxing and the Integer cache

`Integer.valueOf(-128..127)` returns cached instances, so `==` is `true` there.
Outside that range each autobox creates a new object, so `==` is `false` and
`equals()` must be used. Comparing a boxed `Integer` with a primitive `int`
triggers unboxing, so the values are compared correctly.

## Generic repository

`Repository<T extends Identifiable>` stores any `T` that exposes an `id()`.
`Product` and `Supplier` both implement `Identifiable`, so one generic class
serves both without casts.
