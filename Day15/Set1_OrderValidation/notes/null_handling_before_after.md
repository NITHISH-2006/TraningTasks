# Null Handling Before/After - Day 15 Set 1

## Before (null-returning lookup)

```java
// returns null when absent; every caller must remember the check
static Order findOrderById(List<Order> orders, String id) {
    for (Order order : orders) {
        if (order.id().equals(id)) {
            return order;
        }
    }
    return null;
}

Order order = findOrderById(orders, id);
if (order != null) {            // easy to forget -> NullPointerException
    System.out.println(order.amount());
}
```

Problems: the absence is invisible in the signature, the null check is repeated
at every call site, and forgetting it leads to a `NullPointerException`.

## After (`Optional<Order>`)

```java
static Optional<Order> findOrderById(List<Order> orders, String id) {
    return orders.stream().filter(o -> o.id().equals(id)).findFirst();
}

findOrderById(orders, "O-001").map(Order::id).ifPresent(System.out::println); // map + ifPresent
double amount = findOrderById(orders, "O-404").map(Order::amount).orElse(0.0); // default
findOrderById(orders, "O-404").orElseThrow(                                     // explicit failure
        () -> new NoSuchElementException("Order O-404 not found"));
```

The return type now states "there may be no value", `map` chains without a null
check, `orElse` supplies a default and `orElseThrow` fails loudly where a missing
order is a real error. The program prints all three consumption styles.

| Case | Before | After |
|---|---|---|
| Found | value | `Optional.of(value)` -> `map`/`ifPresent` |
| Not found, default ok | `null` + manual default | `orElse(default)` |
| Not found, must fail | `null` + manual throw | `orElseThrow(...)` |

## Lambda capture

`Predicate<Order> modern = order -> order.amount() >= loyaltyThreshold;` captures
`loyaltyThreshold`. A lambda may only capture **effectively final** locals (assigned
once and never changed), which is why the variable is never reassigned after
declaration.
