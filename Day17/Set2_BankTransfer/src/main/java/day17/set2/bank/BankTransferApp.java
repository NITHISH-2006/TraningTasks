package day17.set2.bank;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

public class BankTransferApp {

    public static void main(String[] args) throws Exception {
        Path base = args.length > 0 ? Path.of(args[0]) : Path.of(".");
        Files.createDirectories(base.resolve("data"));
        Files.createDirectories(base.resolve("output"));

        ConnectionFactory factory = new ConnectionFactory(base);
        initSchema(factory);
        TransferService service = new TransferService(factory);

        System.out.println("DAY 17 SET 2 - BANK TRANSFER SERVICE WITH CONCURRENCY (H2)");

        System.out.println();
        System.out.println("1) Race condition on a shared balance and its fixes:");
        ConcurrencyDemo.runRaceDemos();

        System.out.println();
        System.out.println("2) Platform threads vs virtual threads for 10,000 I/O tasks:");
        ConcurrencyDemo.runThreadStrategyDemo();

        System.out.println();
        System.out.println("3) JDBC transfer with setAutoCommit(false)/commit/rollback:");
        System.out.printf(Locale.US, "   before: acc1=%s acc2=%s%n",
                service.balanceOf(1).toPlainString(), service.balanceOf(2).toPlainString());
        service.transferWithTransaction(1, 2, new BigDecimal("100.00"));
        System.out.printf(Locale.US, "   after  100 acc1->acc2: acc1=%s acc2=%s%n",
                service.balanceOf(1).toPlainString(), service.balanceOf(2).toPlainString());
        try {
            service.transferWithTransaction(1, 2, new BigDecimal("999999.00"));
            System.out.println("   unexpected success");
        } catch (SQLException ex) {
            System.out.println("   rejected: " + ex.getMessage());
            System.out.printf(Locale.US, "   rolled back: acc1=%s acc2=%s%n",
                    service.balanceOf(1).toPlainString(), service.balanceOf(2).toPlainString());
        }

        System.out.println();
        System.out.println("4) Stored procedure via CallableStatement (SQLException -> TransferFailedException):");
        BigDecimal remaining = service.transferViaProcedure(2, 3, new BigDecimal("50.00"));
        System.out.println("   procedure transfer 50 acc2->acc3 ok, acc2 remaining=" + remaining.toPlainString());
        try {
            service.transferViaProcedure(3, 4, new BigDecimal("1000000.00"));
            System.out.println("   unexpected success");
        } catch (TransferFailedException ex) {
            System.out.println("   business exception: " + ex.getMessage());
            System.out.println("   cause: " + ex.getCause().getClass().getSimpleName());
        }
        System.out.printf(Locale.US, "   balances: acc3=%s acc4=%s%n",
                service.balanceOf(3).toPlainString(), service.balanceOf(4).toPlainString());

        System.out.println();
        System.out.println("5) ConcurrentHashMap account cache:");
        AccountCache cache = new AccountCache(factory);
        Account first = cache.get(1);
        Account second = cache.get(1);
        System.out.println("   first  = " + first);
        System.out.println("   second = " + second);
        System.out.println("   same cached instance? " + (first == second) + ", cache size=" + cache.size());
        System.out.println("   HashMap is unsafe here: concurrent put/resize can lose entries or corrupt");
        System.out.println("   the table; ConcurrentHashMap gives thread-safe get/putIfAbsent/computeIfAbsent.");
    }

    private static void initSchema(ConnectionFactory factory) throws SQLException {
        try (Connection conn = factory.open(); Statement st = conn.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE accounts(id INT PRIMARY KEY, name VARCHAR(60), balance DECIMAL(12,2) NOT NULL)");
            st.execute("CREATE ALIAS SP_TRANSFER FOR \"day17.set2.bank.TransferProcedure.transfer\"");
            st.execute("INSERT INTO accounts VALUES(1, 'Asha', 1000.00)");
            st.execute("INSERT INTO accounts VALUES(2, 'Rahul', 1500.00)");
            st.execute("INSERT INTO accounts VALUES(3, 'Neha', 2000.00)");
            st.execute("INSERT INTO accounts VALUES(4, 'Vikram', 500.00)");
            st.execute("INSERT INTO accounts VALUES(5, 'Sara', 800.00)");
        }
    }
}
