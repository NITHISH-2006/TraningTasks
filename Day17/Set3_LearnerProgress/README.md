# Day 17 Set 3 - Learner Progress Service

**Scenario:** A learning platform reads progress from a view and updates progress
rows concurrently.

## Deliverables

- [`src/main/java/day17/set3/learner/`](src/main/java/day17/set3/learner/) - `LearnerDao`, `RetryExecutor`, `ConnectionFactory`, records, driver.
- [`sql/schema-mysql.sql`](sql/schema-mysql.sql) - MySQL `learners` table + `vw_learner_progress`.
- [`output/console_output.txt`](output/console_output.txt) - CRUD, view, batch timing, concurrency, retries, lock timeout.
- [`notes/dao_note.md`](notes/dao_note.md) - batch/retry/timeout/pool design note.

> MySQL root credentials were unavailable, so the runnable demo uses embedded
> **H2** with the equivalent schema; the MySQL DDL is in `sql/`.

## Tasks covered

1. `LearnerDao` full CRUD via `PreparedStatement` with connections from a factory.
2. Read `vw_learner_progress` into records; `addBatch`/`executeBatch` update 500 rows, timed against per-row updates.
3. `Callable` + `Future` with an `ExecutorService` loading 50 learners concurrently.
4. Clear `DataAccessException` with retries; a real row-lock timeout; no credentials/connection strings in messages.
5. Connection-pool explanation and its effect on the DAO (`notes/dao_note.md`).

## Build & run

```powershell
$set = "Day17\Set3_LearnerProgress"
mvn -q -f "$set\pom.xml" compile
$h2 = "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar"
java -cp "$set\target\classes;$h2" day17.set3.learner.LearnerProgressApp "$set"
```
