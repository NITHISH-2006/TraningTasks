package day17.set3.learner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class LearnerProgressApp {

    private static final String[] COURSES = {"Java", "SQL", "Spring", "Testing"};

    public static void main(String[] args) throws Exception {
        Path base = args.length > 0 ? Path.of(args[0]) : Path.of(".");
        Files.createDirectories(base.resolve("data"));
        Files.createDirectories(base.resolve("output"));

        ConnectionFactory factory = new ConnectionFactory(base);
        initSchema(factory);
        LearnerDao dao = new LearnerDao(factory);

        System.out.println("DAY 17 SET 3 - LEARNER PROGRESS SERVICE (H2)");

        System.out.println();
        System.out.println("1) CRUD via PreparedStatement (connection from factory):");
        dao.create(new Learner(5000, "Test Learner", "Java", 10, 100));
        System.out.println("   created -> " + dao.findById(5000).orElseThrow());
        dao.update(new Learner(5000, "Test Learner", "Java", 20, 100));
        System.out.println("   updated -> " + dao.findById(5000).orElseThrow());
        System.out.println("   total learners = " + dao.count());
        System.out.println("   delete rows = " + dao.delete(5000));
        System.out.println("   find 5000 after delete present? " + dao.findById(5000).isPresent());

        System.out.println();
        System.out.println("2) View vw_learner_progress mapped to records:");
        System.out.printf(Locale.US, "   %-4s %-14s %-8s %5s %5s %8s%n",
                "ID", "NAME", "COURSE", "DONE", "TOTAL", "PERCENT");
        for (LearnerProgress progress : dao.readProgressView(5)) {
            System.out.printf(Locale.US, "   %-4d %-14s %-8s %5d %5d %7.2f%%%n",
                    progress.learnerId(), progress.name(), progress.course(),
                    progress.completedLessons(), progress.totalLessons(), progress.percent());
        }

        List<Learner> current = dao.list();
        List<Learner> perRowList = bump(current);
        List<Learner> batchList = bump(current);

        long t1 = System.nanoTime();
        int perRow = dao.updateIndividually(perRowList);
        long perRowMs = (System.nanoTime() - t1) / 1_000_000;

        long t2 = System.nanoTime();
        int batched = dao.updateBatch(batchList, 50);
        long batchMs = (System.nanoTime() - t2) / 1_000_000;

        System.out.println();
        System.out.println("   batch update of " + current.size() + " progress rows:");
        System.out.println("     executeUpdate per row  -> " + perRow + " rows in " + perRowMs + " ms");
        System.out.println("     addBatch/executeBatch -> " + batched + " rows in " + batchMs + " ms");
        System.out.println("     batching groups statements so round-trips and transaction overhead drop.");

        System.out.println();
        System.out.println("3) Callable + Future: load 50 learners concurrently:");
        int loaded = loadConcurrently(dao, 50);
        System.out.println("   loaded " + loaded + "/50 learners via Callable + Future (fixed pool of 10)");

        System.out.println();
        System.out.println("4) SQLException handling, timeouts and retries:");
        int[] calls = {0};
        int count = RetryExecutor.withRetry(() -> {
            calls[0]++;
            if (calls[0] < 3) {
                throw new SQLException("transient: connection reset");
            }
            return dao.count();
        }, 4, 50);
        System.out.println("   retry succeeded on attempt " + calls[0] + ", count=" + count);
        try {
            RetryExecutor.withRetry(() -> {
                throw new SQLException("permanent failure");
            }, 2, 10);
        } catch (DataAccessException ex) {
            System.out.println("   gave up: " + ex.getMessage()
                    + " (cause " + ex.getCause().getClass().getSimpleName() + ")");
            System.out.println("   message leaks connection string? "
                    + ex.getMessage().toLowerCase(Locale.ROOT).contains("jdbc"));
        }
        demonstrateLockTimeout(factory);

        System.out.println();
        System.out.println("5) Connection pool note: see notes/dao_note.md (DTO/DAO unchanged; factory swaps to a pool).");
    }

    private static int loadConcurrently(LearnerDao dao, int count) throws InterruptedException, ExecutionException {
        List<Callable<Learner>> tasks = new ArrayList<>();
        for (int id = 1; id <= count; id++) {
            int learnerId = id;
            tasks.add(() -> dao.findById(learnerId)
                    .orElseThrow(() -> new SQLException("missing learner " + learnerId)));
        }
        try (ExecutorService pool = Executors.newFixedThreadPool(10)) {
            List<Future<Learner>> futures = pool.invokeAll(tasks);
            int loaded = 0;
            for (Future<Learner> future : futures) {
                future.get();
                loaded++;
            }
            return loaded;
        }
    }

    private static void demonstrateLockTimeout(ConnectionFactory factory) throws SQLException {
        try (Connection holder = factory.open(); Connection waiter = factory.open()) {
            holder.setAutoCommit(false);
            waiter.setAutoCommit(false);
            try (Statement st = holder.createStatement()) {
                st.executeUpdate("UPDATE learners SET completed_lessons = completed_lessons WHERE id = 1");
            }
            try (Statement st = waiter.createStatement()) {
                st.execute("SET LOCK_TIMEOUT 500");
                long start = System.nanoTime();
                try {
                    st.executeUpdate("UPDATE learners SET completed_lessons = completed_lessons WHERE id = 1");
                    System.out.println("   lock timeout: unexpectedly acquired the row");
                } catch (SQLException ex) {
                    long ms = (System.nanoTime() - start) / 1_000_000;
                    DataAccessException wrapped =
                            new DataAccessException("row lock wait timed out after ~" + ms + " ms", ex);
                    System.out.println("   " + wrapped.getMessage()
                            + " (cause " + ex.getClass().getSimpleName() + ")");
                }
            } finally {
                waiter.rollback();
                holder.rollback();
            }
        }
    }

    private static List<Learner> bump(List<Learner> learners) {
        List<Learner> updated = new ArrayList<>(learners.size());
        for (Learner learner : learners) {
            int next = Math.min(learner.totalLessons(), learner.completedLessons() + 1);
            updated.add(new Learner(learner.id(), learner.name(), learner.course(),
                    next, learner.totalLessons()));
        }
        return updated;
    }

    private static void initSchema(ConnectionFactory factory) throws SQLException {
        try (Connection conn = factory.open(); Statement st = conn.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE learners(id INT PRIMARY KEY, name VARCHAR(60) NOT NULL, "
                    + "course VARCHAR(60) NOT NULL, completed_lessons INT NOT NULL, total_lessons INT NOT NULL)");
            st.execute("CREATE VIEW vw_learner_progress AS SELECT id AS learner_id, name, course, "
                    + "completed_lessons, total_lessons, "
                    + "CAST(completed_lessons * 100.0 / total_lessons AS DECIMAL(5,2)) AS percent "
                    + "FROM learners");
            for (int i = 1; i <= 500; i++) {
                String course = COURSES[i % COURSES.length];
                String name = String.format("Learner-%03d", i);
                int completed = i % 100;
                st.execute(String.format(Locale.US,
                        "INSERT INTO learners VALUES(%d, '%s', '%s', %d, 100)", i, name, course, completed));
            }
        }
    }
}
