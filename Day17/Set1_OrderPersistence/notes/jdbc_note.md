# JDBC Note - Day 17 Set 1

## MySQL vs H2 in this project

The assignment targets MySQL stored procedures and views. MySQL root credentials
were not available in this environment, so the runnable demo uses **embedded H2**
with the same logical schema. `sql/schema-mysql.sql` contains the true MySQL DDL
including `sp_place_order` (IN/OUT params, `SIGNAL`, `ROLLBACK`) and
`vw_order_summary`.

| Feature | MySQL | H2 (used here) |
|---|---|---|
| view `vw_order_summary` | real view | real view (`CREATE VIEW`) |
| `sp_place_order` | stored procedure with IN/OUT | `CREATE ALIAS` to a Java method `OrderProcedure.placeOrder(Connection, int, int, int)` |
| `CallableStatement` IN/OUT | supported | supported: `{? = call SP_PLACE_ORDER(?, ?, ?)}` with `registerOutParameter` |
| rollback on failure | procedure `ROLLBACK` / caller | method throws `SQLException`, caller `rollback()` |

The H2 alias method declares `Connection` as its first parameter; H2 supplies the
current connection implicitly (it is not a SQL parameter), so the procedure runs
inside the caller's transaction.

## SQL injection

```java
String sql = "SELECT COUNT(*) FROM orders WHERE status = '" + input + "'"; // Statement
```

With `input = ' OR '1'='1` the predicate becomes
`status = '' OR '1'='1'`, which matches every row. `PreparedStatement` binds the
input as data (`setString`), so the same string is compared literally and matches
zero rows.

## Why each concurrent task needs its own Connection

A `Connection` is **not thread-safe**, and `setAutoCommit(false)` plus
`commit()`/`rollback()` are per-connection transaction state. If threads shared a
connection they would interleave each other's uncommitted work and one thread's
`rollback` would discard another's changes. Each task calls `factory.open()` to
get its own connection; a pool simply recycles physical connections, still one
checked-out connection per task.

## try-with-resources ordering

Resources close in reverse declaration order. Nesting `Connection`, then
`PreparedStatement`, then `ResultSet` guarantees the statement/result set are
closed before the connection returns to service.
