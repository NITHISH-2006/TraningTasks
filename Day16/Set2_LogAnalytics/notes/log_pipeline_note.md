# Log Pipeline Note - Day 16 Set 2

## Staged pipeline with layered exceptions

```text
read     -> LogIoException         (file cannot be read)
parse    -> LogParseException      (bad timestamp, missing field, unknown level)
validate -> LogValidationException (negative duration, empty message)
store    -> in-memory List<LogEntry>
```

All three extend `LogProcessingException`. The per-line loop catches `parse` and
`validate` separately so a single bad line is counted and skipped - the batch is
never aborted. The `read` stage is a whole-file failure and is rethrown as
`LogIoException`.

## Per-line resilience

Mixed formats are supported: plain `HH:mm:ss` and ISO
`2024-03-15T10:15:30`. Blank lines are counted and skipped. Malformed lines are
counted under the failing stage and a sample is shown; parsing continues.

## ArithmeticException

`int percent = errors * 100 / total` throws `ArithmeticException: / by zero`
when `total == 0`. Because both operands are `int`, Java performs **integer**
division. Note: `double` division by zero does NOT throw - it yields
`Infinity`/`NaN`, so the guard must use integer division (or an explicit empty
check). The safe version uses a ternary default of `0.0`.

## Retry helper

```java
@FunctionalInterface
interface Transformer<T, R> { R apply(T input) throws Exception; }

static <T, R> R withRetry(Transformer<T, R> t, T input, int attempts) throws Exception { ... }
```

A functional interface may declare checked exceptions. `withRetry` retries up to
`attempts` times, printing each transient failure, and rethrows the last error if
all attempts fail.

## Sequential vs parallel stream

`groupingBy(counting)` and `groupingBy(averagingInt)` produce identical results
in both modes (`Stats.equals` confirms). For ~500 entries the parallel
fork/join overhead makes it slower than sequential; parallelism pays off only for
larger batches or CPU-heavy per-element work.
