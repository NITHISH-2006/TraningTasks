# Refactoring Note - Day 15 Set 2

## Legacy vs refactored (behaviour preserved)

`LegacyFeeCalculator` applies the three discounts with `if` blocks and returns a
**nullable `Double`**. `FeeCalculator` expresses the same sequence as a composed
`DiscountRule` and returns `Optional<Double>`:

```java
DiscountRule standard = EARLY_BIRD.andThen(SIBLING).andThen(SCHOLARSHIP);
```

For every valid account the two produce the **same number** (the run prints
`MATCH=true`); for the invalid account legacy returns `null` and the refactored
version returns `Optional.empty()`, which the caller handles with
`orElse(fallback)`. Behaviour for valid input is unchanged; the failure signal is
now explicit in the type instead of a surprise `null`.

## Order of application

Discounts are multiplicative, so order matters:

| Composition | Effective steps | On 10,000 |
|---|---|---|
| `percentOff.andThen(flatOff)` | 10% off, then 500 off | 9,000 - 500 = **8,500** |
| `percentOff.compose(flatOff)` | 500 off, then 10% off | (10,000 - 500) x 0.9 = **8,550** |

`a.andThen(b)` runs `a` then `b`; `a.compose(b)` runs `b` then `a`.

## Method references (all four kinds)

| Kind | Example | Meaning |
|---|---|---|
| static | `Integer::parseInt` | calls `Integer.parseInt(x)` |
| bound instance | `System.out::println` | bound to a specific object |
| unbound instance | `String::toUpperCase` | first arg becomes the receiver |
| constructor | `ArrayList::new` | calls `new ArrayList<>()` |

## Optional misuse corrected

- **As a field:** `Optional` is not `Serializable` and adds a wrapper for no
  benefit; store the plain value (nullable) or require it.
- **As a parameter:** forces every caller to wrap; accept the value (or overload)
  instead.
- **`isPresent()` + `get()`:** no better than a null check; use `map`, `orElse`,
  `orElseThrow`, `ifPresent`.
