# DAO, Batch, Retries & Pooling - Day 17 Set 3

## DAO + factory

`LearnerDao` receives a `ConnectionFactory` and calls `factory.open()` in every
method. Today that is `DriverManager`; tomorrow the factory can return pooled
connections **without changing the DAO or the records**.

## Batch updates

`addBatch()` queues statements with their bound parameters and `executeBatch()`
sends them together:

```java
ps.setInt(1, learner.completedLessons());
ps.setInt(2, learner.id());
ps.addBatch();
if (++pending == batchSize) ps.executeBatch();
```

This cuts network round-trips and transaction overhead. In the run, 500 updates
took ~70 ms one-by-one versus ~47 ms batched (H2 in-process, so the gap is
smaller than a networked MySQL would show). Keep `batchSize` modest (e.g. 50-500)
to bound memory.

## Timeouts, retries and clear exceptions

- Every `PreparedStatement` sets `setQueryTimeout(5)`.
- A real **row-lock timeout** is demonstrated: while one transaction holds a row,
  a second connection with `SET LOCK_TIMEOUT 500` waits ~510 ms then throws
  `JdbcSQLTimeoutException`. It is wrapped in `DataAccessException` with a clear
  message.
- `RetryExecutor.withRetry(action, attempts, backoff)` retries transient
  `SQLException`s with a small backoff and finally throws `DataAccessException`
  with the last cause.
- Messages never include the JDBC URL, user or password. Connection details stay
  inside `ConnectionFactory`; exceptions surface only what the caller needs.

## Connection pooling

Opening a physical connection is expensive (TCP handshake, authentication, session
setup). A **connection pool** (HikariCP, Apache DBCP) keeps warm connections and
hands them out on demand:

```java
try (Connection conn = dataSource.getConnection()) { ... } // returns to pool on close
```

Impact on the DAO:

- No change to queries or records - still `PreparedStatement` + try-with-resources.
- `ConnectionFactory` becomes a thin wrapper over a `DataSource`/pool.
- `close()` returns the connection to the pool instead of closing it, so the same
  try-with-resources code keeps working.
- Pool size bounds concurrency and prevents overwhelming the database.
