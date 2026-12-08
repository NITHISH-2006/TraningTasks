# Test Lifecycle Note - Day 18 Set 3

JUnit 5 exposes four lifecycle hooks:

| Annotation | Runs | Typical use |
|---|---|---|
| `@BeforeAll` | Once before all tests (must be `static` unless `@TestInstance(PER_CLASS)`) | Open an expensive shared resource: DB pool, rate table, server |
| `@BeforeEach` | Before every test | Reset mutable state / fresh fixtures |
| `@AfterEach` | After every test | Clean up per-test changes |
| `@AfterAll` | Once after all tests (must be `static`) | Close the shared resource, flush, delete temp data |

## Demonstration

`RateTable.load()` simulates an expensive load (50ms). In
`DiscountServiceLifecycleTest`:

```java
@BeforeAll static void loadOnce()    { rateTable = RateTable.load(); }
@AfterAll  static void releaseOnce() { rateTable.close(); rateTable = null; }
```

The console confirms the resource is opened and closed **exactly once**, even
though two test methods use it:

```text
[BeforeAll] loading expensive rate table once ...
[AfterAll] releasing rate table once ...
```

Compare with `@BeforeEach`/`@AfterEach`, which would load and release the table
before/after *each* method - correct when the resource is cheap or must be
isolated per test, wasteful when it is expensive.

## Rule of thumb

- Expensive + read-only + shared -> `@BeforeAll`/`@AfterAll`.
- Mutable + order-sensitive -> `@BeforeEach`/`@AfterEach`.
- Always release in the `@AfterAll` even if a test fails, to avoid leaks.
- Hooks must not rely on test execution order.
