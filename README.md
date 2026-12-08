# TraningTasks

Hands-on training assignments for the **Mavericks Segue 2026 - Java Foundation** track.

Repository organised by day and by business set. Java tasks include runnable source, console output and complexity notes; database tasks include MySQL 8.4 scripts, normalisation/ER notes and query evidence.

## Structure

```text
TraningTasks/
├── README.md
├── .gitignore
├── Day1/   # DSA basics: search, sort, duplicates, stack/queue, greedy/DP
├── Day2/   # DSA: BST, hashing, graphs, sliding window, two pointers
├── Day3/   # Agile & Scrum: roles, backlog, sprint plan, DoR/DoD
├── Day4/   # Additional Java/practice tasks
├── Day5/   # Databases & normalisation (MySQL 8.4)
│   ├── README.md
│   ├── Set1_RetailInventory/   (schema.sql, seed_data.sql, failing_inserts.sql, notes/, output/)
│   ├── Set2_BankBranch/        (schema.sql, seed_data.sql, notes/, output/)
│   └── Set3_HospitalRecords/   (schema.sql, seed_data.sql, notes/, output/)
├── Day6/   # Functions, aggregation, GROUP BY/HAVING, joins (MySQL 8.4)
│   ├── README.md
│   ├── Set1_RetailSales/       (reports.sql, expected_output.md, notes/)
│   ├── Set2_Insurance/         (reports.sql, expected_output.md, notes/)
│   └── Set3_Telecom/           (reports.sql, expected_output.md, notes/)
├── Day7/   # Joins & subqueries (MySQL 8.4)
│   ├── README.md
│   ├── Set1_Logistics/         (advanced_reports.sql, join_choice_table.md, notes/)
│   ├── Set2_BankLoan/          (advanced_reports.sql, justification.md, notes/)
│   └── Set3_RetailReturns/     (advanced_reports.sql, explanation.md, notes/)
├── Day8/   # CTEs, window functions & transactions (MySQL 8.4)
│   ├── README.md
│   ├── Set1_BankTransfer/      (schema.sql, seed_data.sql, transfer.sql, statement_cte.sql, isolation_level_note.md, ...)
│   ├── Set2_AirlineBooking/    (schema.sql, seed_data.sql, booking_transaction.sql, ranking_report.sql, locking_note.md, ...)
│   └── Set3_RetailReservation/ (schema.sql, seed_data.sql, reservation.sql, rank_report.sql, acid_explanation.md, ...)
├── Day9/   # Views, procedures, functions & cursors (MySQL 8.4)
│   ├── README.md
│   ├── Set1_RetailFulfilment/  (views.sql, procedures.sql, cursor.sql, cursor_vs_setbased.md, ...)
│   ├── Set2_InsurancePremium/  (views.sql, procedures.sql, cursor.sql, comparison.md, ...)
│   └── Set3_TelecomFollowup/   (views.sql, procedures.sql, cursor.sql, timing_comparison.md, ...)
├── Day10/  # Triggers (MySQL 8.4)
│   ├── README.md
│   ├── Set1_RetailPriceAudit/  (triggers.sql, test_evidence.sql, pitfalls_note.md, ...)
│   ├── Set2_BankBalanceGuard/  (triggers.sql, test_evidence.sql, limitations_note.md, ...)
│   └── Set3_HospitalBedCapacity/ (triggers.sql, test_evidence.sql, justification_note.md, ...)
├── Day11/  # Java JDK 25 LTS - introduction & control statements
│   ├── README.md
│   ├── Set1_LoanEligibility/   (src/day11/set1/loan/, output/console_output.txt, notes/Test_Cases.md)
│   ├── Set2_UtilityBilling/    (src/day11/set2/billing/, output/console_output.txt, notes/Boundary_Tests.md)
│   └── Set3_InsurancePremiums/ (src/day11/set3/insurance/, output/console_output.txt, notes/Memory_Model.md)
├── Day12/  # Arrays, enums & OOP (packages day12.setN.<domain>)
│   ├── Set1_InsurancePolicy/   (src/day12/set1/policy/, output/, notes/)
│   ├── Set2_VehicleRental/     (src/day12/set2/rental/, output/, notes/)
│   └── Set3_HospitalBilling/   (src/day12/set3/hospital/, output/, notes/)
├── Day13/  # Interfaces, static/final, String API & Object class
│   ├── Set1_CustomerDedup/     (src/day13/set1/customer/, output/, notes/)
│   ├── Set2_InvoiceFormatter/  (src/day13/set2/invoice/, output/, notes/)
│   └── Set3_AttendanceReport/  (src/day13/set3/attendance/, output/, notes/)
├── Day14/  # Collections framework & generics
│   ├── Set1_SupportTicketQueue/ (src/day14/set1/ticket/, output/, notes/)
│   ├── Set2_RetailInventory/   (src/day14/set2/inventory/, output/, notes/)
│   └── Set3_CourseWaitlist/    (src/day14/set3/waitlist/, output/, notes/)
├── Day15/  # Java 8 features: lambdas, Optional, java.time
│   ├── Set1_OrderValidation/   (src/day15/set1/order/, output/, notes/)
│   ├── Set2_FeeDiscount/       (src/day15/set2/fee/, output/, notes/)
│   └── Set3_InvoiceDueDate/    (src/day15/set3/duedate/, output/, notes/)
├── Day16/  # Exceptions, file I/O & streams
│   ├── Set1_PaymentIngestion/  (src/day16/set1/payment/, data/, output/, notes/)
│   ├── Set2_LogAnalytics/      (src/day16/set2/log/, data/, output/, notes/)
│   └── Set3_SalesAnalytics/    (src/day16/set3/sales/, data/, output/, notes/)
├── Day17/  # Threads, virtual threads & JDBC (Maven + H2, MySQL scripts)
│   ├── Set1_OrderPersistence/  (pom.xml, src/day17/set1/order/, sql/, output/, notes/)
│   ├── Set2_BankTransfer/      (pom.xml, src/day17/set2/bank/, sql/, output/, notes/)
│   └── Set3_LearnerProgress/   (pom.xml, src/day17/set3/learner/, sql/, output/, notes/)
└── Day18/  # Testing & TDD (JUnit 5, Mockito, JaCoCo)
    ├── Set1_LoanRuleTests/     (pom.xml, src/day18/set1/loan/, output/, notes/)
    ├── Set2_BookingMockito/    (pom.xml, src/day18/set2/booking/, output/, notes/)
    └── Set3_DiscountDefect/    (pom.xml, src/day18/set3/discount/, output/, notes/)
```


## Day-wise overview

| Day | Topic | Sets / Contents | Key Deliverables |
|---|---|---|---|
| Day 1 | DSA fundamentals | RetailOrderDesk, BankingTransactions, HospitalAppointments | `src/*.java`, `output/console_output.txt`, `notes/Complexity_Note.md` |
| Day 2 | Data structures & algorithms | Ecommerce, Insurance, Logistics | BST, hash table/map, graph, sliding window, two pointers (`src/`, `output/`, `notes/`) |
| Day 3 | Agile & Scrum | E-commerce (5 roles), Insurance, Bug tracking & release | Role responsibilities, backlog, sprint plan, DoR/DoD, challenge responses (`docs/`) |
| Day 4 | Practice tasks | Java exercises | `src/`, `output/`, `notes/` |
| Day 5 | Databases, normalisation & DDL/DML | RetailInventory, BankBranch, HospitalRecords | `schema.sql`, `seed_data.sql`, failing-insert evidence, normalisation & ER notes, console evidence |
| Day 6 | Functions, aggregation & joins | RetailSales, Insurance, Telecom | `reports.sql`, `expected_output.md`, function/NULL/WHERE vs HAVING demos, notes |
| Day 7 | Joins & subqueries | Logistics, BankLoan, RetailReturns | `advanced_reports.sql`, join/subquery justifications, NOT IN vs NOT EXISTS, scaling notes |
| Day 8 | CTEs, window functions & transactions | BankTransfer, AirlineBooking, RetailReservation | `transfer.sql`, `booking_transaction.sql`, `reservation.sql`, ranking/ratio reports, ACID & isolation notes |
| Day 9 | Views, procedures, functions & cursors | RetailFulfilment, InsurancePremium, TelecomFollowup | `views.sql`, `procedures.sql`, `cursor.sql`, handler/`SIGNAL` demos, cursor vs set-based notes |
| Day 10 | Triggers | RetailPriceAudit, BankBalanceGuard, HospitalBedCapacity | `triggers.sql`, `test_evidence.sql`, row-level/multi-row evidence, pitfalls & JDBC notes |
| Day 11 | Java JDK 25 LTS basics | LoanEligibility, UtilityBilling, InsurancePremiums | Package structure, records/sealed types, pattern switch, loops, `output/console_output.txt`, notes |
| Day 12 | Arrays, enums & OOP | InsurancePolicy, VehicleRental, HospitalBilling | Abstract classes, interfaces, polymorphism, composition, 2D/jagged arrays, class diagram |
| Day 13 | Interfaces, String API & Object class | CustomerDedup, InvoiceFormatter, AttendanceReport | `equals`/`hashCode`/`toString`, records, text blocks, `StringBuilder` vs `StringBuffer` timing, `static`/`final` |
| Day 14 | Collections & generics | SupportTicketQueue, RetailInventory, CourseWaitlist | List/Set/Map/Queue choices, `Comparable`/`Comparator`, iterators, bounded `Repository<T>` |
| Day 15 | Java 8 features | OrderValidation, FeeDiscount, InvoiceDueDate | Lambdas, functional interfaces, method references, `Optional`, `java.time` |
| Day 16 | Exceptions, I/O & streams | PaymentIngestion, LogAnalytics, SalesAnalytics | Custom exceptions, try-with-resources, stream pipelines, collectors, parallel streams |
| Day 17 | Threads, virtual threads & JDBC | OrderPersistence, BankTransfer, LearnerProgress | `synchronized`/atomics, virtual threads, prepared/callable statements, transactions (Maven + H2) |
| Day 18 | Testing & TDD | LoanRuleTests, BookingMockito, DiscountDefect | JUnit 5, parameterised tests, Mockito, JaCoCo coverage, reproduce-and-fix a defect |


## Day details

### Day 1 - DSA Fundamentals
- Linear vs binary search, benchmarking
- Bubble/insertion/selection/merge/quick sort (stability)
- Duplicate detection with hash-based structures
- Custom linked-node stack & queue vs `ArrayDeque`
- Greedy vs DP, divide-and-conquer min/max, weighted-interval scheduling

### Day 2 - Data Structures & Algorithms
- Binary search trees and traversals
- Hash tables with separate chaining vs `HashMap`
- Adjacency-list graphs, BFS/DFS, topological order, cycle detection
- Sliding-window aggregation; two-pointer techniques

### Day 3 - Agile & Scrum
- Agile vs Waterfall (and why Waterfall fails for changing requirements)
- Scrum roles, backlog, user stories & acceptance criteria, sprint planning
- Definition of Ready / Definition of Done and mid-sprint change handling

### Day 5 - Databases, Normalisation and Data Definition (MySQL 8.4)
- 3NF/BCNF design, ER modelling, anomalies and keys
- InnoDB schemas with PK/FK/UNIQUE/CHECK/DEFAULT and referential actions
- DML with failing-constraint evidence, UPDATE/DELETE before/after, `information_schema` exploration
- DROP vs TRUNCATE vs DELETE, ALTER TABLE effects, SQL vs NoSQL comparison

### Day 6 - Functions, Aggregation, Grouping and Joins (MySQL 8.4)
- String/date/math functions for reporting output
- Aggregates with `GROUP BY`/`HAVING`, NULL behaviour (COUNT/SUM/AVG, IFNULL/COALESCE)
- `WHERE` vs `HAVING`, INNER/LEFT/CROSS join usage

### Day 7 - Joins and Subqueries (MySQL 8.4)
- INNER/LEFT/RIGHT/SELF joins for business questions
- Subqueries: IN, EXISTS, ANY, ALL, correlated/uncorrelated and nested
- Rewriting subqueries as joins, NOT IN NULL pitfall vs NOT EXISTS
- Performance/scaling considerations at higher data volumes

### Day 8 - CTEs, Window Functions and Transactions (MySQL 8.4)
- `START TRANSACTION`, `COMMIT`, `ROLLBACK`, savepoints, autocommit and isolation levels
- `SELECT ... FOR UPDATE` locking for bank, seat and stock reservations
- CTEs, correlated subqueries, `ROW_NUMBER`, `RANK`, `DENSE_RANK`, `LAG`, `LEAD`, `SUM() OVER`
- ACID explanation and two-session locking/isolation experiments

### Day 9 - Views, Stored Procedures, Functions and Cursors (MySQL 8.4)
- Security views, updatable views and `WITH CHECK OPTION`
- `IN`/`OUT`/`INOUT` parameters, transactions, `EXIT HANDLER`, `SIGNAL SQLSTATE '45000'`
- Deterministic stored functions and reusable business calculations
- Cursors with `NOT FOUND` handlers versus set-based rewrites with timing/comparison notes

### Day 10 - Triggers (MySQL 8.4)
- `BEFORE`/`AFTER` triggers with `OLD`/`NEW`, audit tables and derived-column maintenance
- `SIGNAL SQLSTATE '45000'` guards and row-level multi-row statement behaviour
- Trigger discovery through `information_schema`, pitfalls, `CHECK`/procedure alternatives and a JDBC test example

### Day 11 - Java JDK 25 LTS
- Packages, records, sealed interfaces and `var`
- `if`/`else`, nested conditions, pattern-matching `switch` expressions with `when` guards
- `for`, enhanced `for`, `do-while`, `continue`, `break` and labelled `break`
- Operator precedence, primitive casting, stack/heap and garbage-collection explanation

### Day 12 - Arrays, Enums and Object-Oriented Programming
- Enums with behaviour; abstract classes and concrete subclasses; runtime polymorphism over a `Policy[]`
- Encapsulation with validated fields; interfaces vs abstract classes; composition (`HAS-A`); open/closed extension
- Rectangular and jagged 2D arrays with per-region/per-branch totals

### Day 13 - Interfaces, `static`/`final`, String API and `Object`
- `equals`/`hashCode`/`toString` contract, deduplication with `HashSet`, records vs handwritten value objects
- String constant pool, immutability, `StringBuilder` vs `StringBuffer` timing, `format`/text blocks/column alignment
- Interfaces with `default`/`static` methods, marker vs functional interfaces, `static` initialisers and `final`

### Day 14 - Collections Framework and Generics
- `List`/`Set`/`Map`/`Queue` implementation choices; `LinkedHashSet` de-duplication; `PriorityQueue` work queue
- `Comparable` and `Comparator.comparing(...).thenComparing(...)`; `HashMap` vs `TreeMap` ordering
- Safe `Iterator` removal vs `ConcurrentModificationException`; wrapper classes; bounded generic `Repository<T>`

### Day 15 - Java 8 Features
- Lambda expressions, `Predicate` composition, custom functional interfaces, method references
- `Optional` handling and common misuse; `andThen`/`compose`
- `java.time` (`LocalDate`, `Period`, `ChronoUnit`), zones, working-day maths and formatters

### Day 16 - Exceptions, File I/O and Streams
- Checked/unchecked exceptions, custom exception hierarchies, try-with-resources, audit logging
- Stream pipelines with `filter`/`map`/`collect`, `groupingBy`/`partitioningBy` and custom `Collector`
- Parallel streams and safe collection; `Collectors.teeing`

### Day 17 - Threads, Virtual Threads and JDBC (Maven + H2)
- Race conditions, `synchronized`/`AtomicLong`, platform pool vs virtual threads; executor results
- JDBC `Connection`/`PreparedStatement`/`CallableStatement`, transactions, commit/rollback and lock timeouts
- SQL-injection demo (statement vs prepared), views, stored procedures; MySQL scripts shipped, run on embedded H2

### Day 18 - Testing and Test-Driven Quality (JUnit 5, Mockito, JaCoCo)
- JUnit 5 assertions, `assertAll`, `assertThrows`, parameterised tests, `@Disabled`, lifecycle hooks
- Mockito `@Mock`/`@InjectMocks`, stubbing success/failure, `verify`/`never`/`ArgumentCaptor`, Optional/stream tests
- Reproduce a defect with a failing test, fix it, and reason about automated vs manual/exploratory testing

## Prerequisites


- **Java (Day 1, 2, 4):** JDK 17+
- **Java (Day 11-18):** JDK 25 LTS (verified with Temurin 25.0.5; Day 18 targets Java 21+)
- **Maven (Day 17-18):** Apache Maven 3.10+ (Day 12-16 build with `javac`)
- **Database:** MySQL 8.4+ for Day 5-10; Day 17/18 ship MySQL scripts but run on embedded H2 2.2.224


## Run Java tasks

```powershell
$set = "Day1\Set1_RetailOrderDesk"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src\*.java" | ForEach-Object { $_.FullName })
java -cp "$set\out" Task1_Search
```

Day 11-16 use packages (`dayNN.setN.<domain>`) with the same `javac` pattern:

```powershell
$set = "Day15\Set1_OrderValidation"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day15.set1.order.OrderValidationApp "$set"
```

Day 17-18 are Maven projects; build/test from the set's `pom.xml`:

```powershell
$set = "Day18\Set1_LoanRuleTests"
mvn -f "$set\pom.xml" clean verify
# HTML coverage: $set\target\site\jacoco\index.html
```

Day 17 JDBC mains run on embedded H2 (bundled by Maven):

```powershell
$set = "Day17\Set1_OrderPersistence"
$h2 = "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar"
mvn -q -f "$set\pom.xml" clean compile
java -cp "$set\target\classes;$h2" day17.set1.order.OrderServiceApp "$set"
```


## Run SQL scripts (MySQL 8.4)

```sql
SOURCE Day5/Set1_RetailInventory/schema.sql;
SOURCE Day5/Set1_RetailInventory/seed_data.sql;
-- Day 6/7: run reports after creating/loading the assumed sample tables
SOURCE Day6/Set1_RetailSales/reports.sql;
-- Day 8-10: each set includes schema.sql and seed_data.sql; run them first
SOURCE Day8/Set1_BankTransfer/schema.sql;
SOURCE Day8/Set1_BankTransfer/seed_data.sql;
SOURCE Day8/Set1_BankTransfer/transfer.sql;
SOURCE Day9/Set1_RetailFulfilment/views.sql;
SOURCE Day10/Set1_RetailPriceAudit/triggers.sql;
```
