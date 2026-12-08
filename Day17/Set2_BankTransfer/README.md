# Day 17 Set 2 - Bank Transfer Service with Concurrency

**Scenario:** A bank's transfer service must stay correct when many transfers run
in parallel.

## Deliverables

- [`src/main/java/day17/set2/bank/`](src/main/java/day17/set2/bank/) - `TransferService`, `TransferProcedure`, `AccountCache`, `ConcurrencyDemo`, driver.
- [`sql/schema-mysql.sql`](sql/schema-mysql.sql) - MySQL `accounts` table + `sp_transfer` (IN/OUT).
- [`output/console_output.txt`](output/console_output.txt) - race/fix results, timing table, rollback evidence, cache.
- [`notes/concurrency_note.md`](notes/concurrency_note.md) - concurrency and JDBC notes.

> MySQL root credentials were unavailable, so the runnable demo uses embedded
> **H2**; `sp_transfer` is an H2 `CREATE ALIAS` to a Java method while the true
> MySQL procedure is in `sql/schema-mysql.sql`.

## Tasks covered

1. Race condition demonstrated; fixed with `synchronized` and `AtomicLong` (final balance verified).
2. Platform pool vs virtual-thread-per-task for 10,000 I/O tasks with time + memory observations.
3. `TransferService` JDBC: `setAutoCommit(false)`, debit/credit, commit, rollback on failure.
4. Stored procedure via `CallableStatement`; `SQLException` mapped to `TransferFailedException`.
5. `ConcurrentHashMap` account cache and why `HashMap` is unsafe.

## Build & run

```powershell
$set = "Day17\Set2_BankTransfer"
mvn -q -f "$set\pom.xml" compile
$h2 = "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar"
java -cp "$set\target\classes;$h2" day17.set2.bank.BankTransferApp "$set"
```
