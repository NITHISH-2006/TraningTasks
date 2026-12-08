# Exception Handling - Day 16 Set 1

## Exception hierarchy

```text
Exception
 └─ PaymentException                 (checked base)
     ├─ ValidationException
     │   └─ InvalidAmountException   (bad/negative amount, chains the cause)
     └─ ReconciliationException      (totals do not match)
```

Catch blocks are ordered **narrowest first**:

```java
catch (InvalidAmountException ex) { ... }   // most specific
catch (ValidationException ex)    { ... }   // parent
catch (PaymentException ex)       { ... }   // base
```

If a broader type were caught first, the compiler rejects the unreachable
narrower catch - a useful guard against wrong ordering.

## Cause chaining

`InvalidAmountException("amount not numeric: 'abc'", numberFormatException)`
records the original `NumberFormatException` as the cause, so the root problem is
not lost. The `message` is for humans; `getCause()` is for debugging.

## try-with-resources and closing order

```java
try (LineSource source = new LineSource(csv);   // declared 1st
     AuditWriter audit = new AuditWriter(path)) { // declared 2nd
    ...
}
```

Resources close in **reverse declaration order**: `AuditWriter` first, then
`LineSource`. The run prints both close messages to prove the order. Every
resource implements `AutoCloseable`.

## Anti-patterns removed

1. **Swallowing an exception** - `catch (Exception e) { return 0.0; }` hides the
   failure and silently produces a wrong value. Fixed by catching the specific
   `NumberFormatException` and wrapping it in `InvalidAmountException` so the
   caller can react and the cause is preserved.
2. **Catching `Exception` broadly** - it also catches unrelated programming
   errors (e.g. `NullPointerException`), masking bugs. Fixed by catching the
   narrowest meaningful type.

## Stream aggregation

- Failures per error type:
  `failures.stream().collect(groupingBy(Failure::errorType, counting()))`
- Amount per payment mode:
  `valid.stream().collect(groupingBy(PaymentRecord::mode, summingDouble(PaymentRecord::amount)))`
