# Day 17 - Threads, Virtual Threads & JDBC

Topics: threads · `synchronized` / `AtomicLong` · `ExecutorService` · virtual
threads · JDBC `Connection`/`PreparedStatement`/`CallableStatement` ·
transactions · DAO · batching · connection pooling.

Each set is a standalone **Maven** project (Java 21 release, embedded H2).

> **Database note:** MySQL 8 is installed but root credentials were unavailable,
> so all three demos run on embedded **H2**. Each set ships the real MySQL DDL
> (including stored procedures and views) under `sql/`; on H2 the stored
> procedures are modelled with `CREATE ALIAS` to Java methods, and
> `CallableStatement` IN/OUT parameters, transactions and rollbacks are exercised
> for real.

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_OrderPersistence/` | `OrderDao` CRUD, `sp_place_order` via `CallableStatement` + rollback, SQL injection, view mapping, 20 concurrent placements | `pom.xml`, `src/`, `sql/schema-mysql.sql`, `output/`, `notes/jdbc_note.md` |
| 2 | `Set2_BankTransfer/` | race condition + `synchronized`/`AtomicLong`, platform vs virtual threads, JDBC transfer transactions, procedure + business exception, `ConcurrentHashMap` cache | `pom.xml`, `src/`, `sql/schema-mysql.sql`, `output/`, `notes/concurrency_note.md` |
| 3 | `Set3_LearnerProgress/` | `LearnerDao` CRUD, view, batch updates, `Callable`/`Future`, retries, row-lock timeout, pooling note | `pom.xml`, `src/`, `sql/schema-mysql.sql`, `output/`, `notes/dao_note.md` |

## Build & run (each set)

```powershell
$set = "Day17\Set1_OrderPersistence"   # or Set2_BankTransfer / Set3_LearnerProgress
mvn -q -f "$set\pom.xml" clean compile
$h2 = "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar"
java -cp "$set\target\classes;$h2" day17.set1.order.OrderServiceApp "$set"
```

`mvn compile exec:java` also works from inside a set folder (uses the default
base dir = project root). Requires JDK 21+ (verified with Temurin 25.0.5).
