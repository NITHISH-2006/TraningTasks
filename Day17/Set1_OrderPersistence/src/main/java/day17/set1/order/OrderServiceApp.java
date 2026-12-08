package day17.set1.order;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class OrderServiceApp {

    public static void main(String[] args) throws Exception {
        Path base = args.length > 0 ? Path.of(args[0]) : Path.of(".");
        Files.createDirectories(base.resolve("data"));
        Files.createDirectories(base.resolve("output"));

        ConnectionFactory factory = new ConnectionFactory(base);
        initSchema(factory);

        System.out.println("DAY 17 SET 1 - ORDER SERVICE PERSISTENCE (H2)");
        System.out.println();

        OrderDao dao = new OrderDao(factory);

        System.out.println("CRUD via PreparedStatement + try-with-resources:");
        dao.create(new Order(500, 5, 3, "NEW"));
        System.out.println("  created order 500 -> " + dao.findById(500).orElseThrow());
        System.out.println("  updateStatus rows = " + dao.updateStatus(500, "SHIPPED"));
        System.out.println("  after update -> " + dao.findById(500).orElseThrow());
        System.out.println("  list size = " + dao.list().size());
        System.out.println("  delete rows = " + dao.delete(500));
        Optional<Order> gone = dao.findById(500);
        System.out.println("  find 500 after delete present? " + gone.isPresent());

        System.out.println();
        System.out.println("View vw_order_summary -> ResultSet mapped to records:");
        System.out.printf(Locale.US, "  %-4s %-12s %4s %-8s %10s%n", "ID", "PRODUCT", "QTY", "STATUS", "AMOUNT");
        for (OrderSummary summary : dao.listSummary()) {
            System.out.printf(Locale.US, "  %-4d %-12s %4d %-8s %10.2f%n",
                    summary.id(), summary.product(), summary.quantity(), summary.status(),
                    summary.amount().doubleValue());
        }

        System.out.println();
        System.out.println("SQL injection: concatenated Statement vs PreparedStatement");
        String attack = "' OR '1'='1";
        int statementCount = countWithStatement(factory, attack);
        int preparedCount = countWithPrepared(factory, attack);
        System.out.println("  input = " + attack);
        System.out.println("  Statement (concatenated) returned " + statementCount + " rows  <-- injection succeeded");
        System.out.println("  PreparedStatement (bound)  returned " + preparedCount + " rows  <-- injection blocked");

        System.out.println();
        System.out.println("Stored procedure call + rollback on insufficient stock:");
        rollbackDemonstration(factory);

        System.out.println();
        System.out.println("Concurrent placement with ExecutorService (virtual-thread-per-task):");
        int success = placeConcurrently(factory, 20);
        System.out.println("  placed " + success + "/20 orders concurrently");
        System.out.println("  each task opens its OWN connection: a JDBC Connection is not thread-safe,");
        System.out.println("  and setAutoCommit/commit/rollback state is per-connection, so sharing one would");
        System.out.println("  mix transactions across threads. A pool would hand one connection to each task.");

        System.out.println();
        System.out.println("Final state:");
        System.out.println("  total orders   = " + dao.list().size());
        System.out.println("  view rows      = " + dao.listSummary().size());
        System.out.println("  product 20 stock remaining = " + stockOf(factory, 20));
    }

    private static void initSchema(ConnectionFactory factory) throws SQLException {
        try (Connection conn = factory.open(); Statement st = conn.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE products(id INT PRIMARY KEY, name VARCHAR(60), price DECIMAL(10,2), stock INT)");
            st.execute("CREATE TABLE orders(id INT PRIMARY KEY, product_id INT NOT NULL, quantity INT NOT NULL, "
                    + "status VARCHAR(20) NOT NULL, created TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_product FOREIGN KEY(product_id) REFERENCES products(id))");
            st.execute("CREATE VIEW vw_order_summary AS SELECT o.id AS id, p.name AS product, "
                    + "o.quantity AS quantity, o.status AS status, "
                    + "CAST(o.quantity * p.price AS DECIMAL(12,2)) AS amount "
                    + "FROM orders o JOIN products p ON p.id = o.product_id");
            st.execute("CREATE ALIAS SP_PLACE_ORDER FOR \"day17.set1.order.OrderProcedure.placeOrder\"");
            for (int i = 1; i <= 20; i++) {
                st.execute(String.format(Locale.US,
                        "INSERT INTO products VALUES(%d, 'Product-%02d', %.2f, 100)", i, i, 10.0 + i));
            }
            st.execute("INSERT INTO products VALUES(999, 'LimitedItem', 999.00, 5)");
            st.execute("INSERT INTO orders(id, product_id, quantity, status) VALUES(1, 1, 2, 'PLACED')");
            st.execute("INSERT INTO orders(id, product_id, quantity, status) VALUES(2, 2, 2, 'SHIPPED')");
            st.execute("INSERT INTO orders(id, product_id, quantity, status) VALUES(3, 3, 2, 'PLACED')");
        }
    }

    private static int countWithStatement(ConnectionFactory factory, String input) throws SQLException {
        try (Connection conn = factory.open(); Statement st = conn.createStatement()) {
            String sql = "SELECT COUNT(*) FROM orders WHERE status = '" + input + "'";
            try (ResultSet rs = st.executeQuery(sql)) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int countWithPrepared(ConnectionFactory factory, String input) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE status = ?")) {
            ps.setString(1, input);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void rollbackDemonstration(ConnectionFactory factory) throws SQLException {
        try (Connection conn = factory.open()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall("{? = call SP_PLACE_ORDER(?, ?, ?)}")) {
                cs.registerOutParameter(1, Types.INTEGER);
                cs.setInt(2, 9001);
                cs.setInt(3, 999);
                cs.setInt(4, 50);
                cs.execute();
                conn.commit();
                System.out.println("  unexpected success, remaining = " + cs.getInt(1));
            } catch (SQLException ex) {
                conn.rollback();
                System.out.println("  procedure rejected order: " + ex.getMessage());
                System.out.println("  rolled back -> stock 999 = " + stockOf(factory, 999)
                        + ", order 9001 exists = " + orderExists(factory, 9001));
            }
        }
    }

    private static int placeConcurrently(ConnectionFactory factory, int count) throws InterruptedException {
        List<Future<Integer>> futures = new ArrayList<>();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= count; i++) {
                int orderId = 1000 + i;
                int productId = i;
                futures.add(pool.submit(() -> placeConcurrent(factory, orderId, productId, 2)));
            }
            int success = 0;
            for (Future<Integer> future : futures) {
                try {
                    future.get();
                    success++;
                } catch (ExecutionException ex) {
                    System.out.println("  task failed: " + ex.getCause().getMessage());
                }
            }
            return success;
        }
    }

    private static int placeConcurrent(ConnectionFactory factory, int orderId, int productId, int quantity)
            throws SQLException {
        try (Connection conn = factory.open()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall("{? = call SP_PLACE_ORDER(?, ?, ?)}")) {
                cs.registerOutParameter(1, Types.INTEGER);
                cs.setInt(2, orderId);
                cs.setInt(3, productId);
                cs.setInt(4, quantity);
                cs.execute();
                int remaining = cs.getInt(1);
                conn.commit();
                return remaining;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private static int stockOf(ConnectionFactory factory, int productId) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("SELECT stock FROM products WHERE id = ?")) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static boolean orderExists(ConnectionFactory factory, int orderId) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM orders WHERE id = ?")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    static {
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "warn");
    }
}
