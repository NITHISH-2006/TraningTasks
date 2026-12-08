package day17.set1.order;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private final String url;

    public ConnectionFactory(Path base) {
        String dir = base.toAbsolutePath().toString().replace('\\', '/');
        this.url = "jdbc:h2:file:" + dir + "/data/orderdb;DB_CLOSE_DELAY=-1";
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, USER, PASSWORD);
    }
}
