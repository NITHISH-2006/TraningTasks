# Concurrency & JDBC Note - Day 17 Set 2

## Race condition and fixes

`value = value + 1` on a shared `long` is a non-atomic read-modify-write. With 16
threads x 50,000 increments the plain version lost hundreds of thousands of
updates. Two correct fixes:

- `synchronized void increment()` - mutual exclusion via the object monitor.
- `AtomicLong.incrementAndGet()` - lock-free CAS (compare-and-swap).

Both reach the expected 800,000.

## Platform vs virtual threads

| Strategy | 10,000 tasks x 10 ms sleep | Why |
|---|---|---|
| fixed platform pool (200) | ~560 ms | OS threads are heavy; bounded concurrency serializes waves |
| virtual-thread-per-task | ~100 ms | thousands sleep concurrently on a few carrier threads |

A platform thread reserves ~1 MB of stack **off-heap**; 10,000 live platform
threads would need ~10 GB. Virtual threads are small heap objects, so 10,000
mostly-sleeping tasks stay cheap. Virtual threads shine for **I/O-bound** work,
not CPU-bound work.

## Transactions

```java
conn.setAutoCommit(false);
debit(...);   // UPDATE ... WHERE balance >= ?
credit(...);  // UPDATE ...
conn.commit(); // or conn.rollback() in catch
```

The guarded debit (`WHERE balance >= ?` checking `executeUpdate() == 1`) prevents
overdraft atomically. Any failure triggers `rollback`, restoring both balances
(the demo shows unchanged balances after a rejected transfer).

## Stored procedure + business exception

`{? = call SP_TRANSFER(?, ?, ?)}` with an OUT parameter returns the remaining
balance. On MySQL this is `sp_transfer` (see `sql/schema-mysql.sql`); on H2 it is
`CREATE ALIAS` to `TransferProcedure.transfer`. The service catches `SQLException`
and rethrows a checked `TransferFailedException`, keeping JDBC details out of the
business layer and preserving the cause.

## ConcurrentHashMap cache

`AccountCache` uses `get` + `putIfAbsent` for a thread-safe, compute-once cache.
A plain `HashMap` is unsafe under concurrency: simultaneous `put` during a resize
can lose entries or corrupt the bucket table, and reads can see inconsistent
state. `ConcurrentHashMap` guards buckets and makes `putIfAbsent`/`computeIfAbsent`
atomic.
