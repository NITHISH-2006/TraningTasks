# Day 17 Set 1 - Order Service Persistence Layer

**Scenario:** An order service performs CRUD in a database, places orders via a
stored procedure, and handles 20 concurrent placements.

## Deliverables

- [`src/main/java/day17/set1/order/`](src/main/java/day17/set1/order/) - `OrderDao`, `OrderProcedure`, `ConnectionFactory`, records, driver.
- [`sql/schema-mysql.sql`](sql/schema-mysql.sql) - MySQL DDL: tables, `vw_order_summary`, `sp_place_order` (IN/OUT), seed data.
- [`output/console_output.txt`](output/console_output.txt) - CRUD, view, injection, rollback and concurrency evidence.
- [`notes/jdbc_note.md`](notes/jdbc_note.md) - MySQL-vs-H2 mapping and design notes.

> MySQL root credentials were unavailable, so the runnable demo uses embedded
> **H2** with the equivalent schema. The stored procedure is an H2
> `CREATE ALIAS` to a Java method; `CallableStatement` with IN/OUT and
> `rollback` are exercised for real.

## Tasks covered

1. `OrderDao` create/findById/updateStatus/delete/list with `PreparedStatement` + try-with-resources.
2. `sp_place_order` via `CallableStatement` (IN + OUT), rollback on insufficient stock.
3. SQL injection with a concatenated `Statement` (succeeds) vs `PreparedStatement` (blocked).
4. `vw_order_summary` read from a `ResultSet` mapped to `OrderSummary` records.
5. `ExecutorService` virtual-thread-per-task placing 20 orders, each task with its own connection.

## Build & run

```powershell
$set = "Day17\Set1_OrderPersistence"
mvn -q -f "$set\pom.xml" compile
$h2 = "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar"
java -cp "$set\target\classes;$h2" day17.set1.order.OrderServiceApp "$set"
```

Or, from inside the set folder: `mvn compile exec:java`.
