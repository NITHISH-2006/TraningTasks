package day17.set2.bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;

public class AccountCache {

    private final ConnectionFactory factory;
    private final ConcurrentHashMap<Integer, Account> cache = new ConcurrentHashMap<>();

    public AccountCache(ConnectionFactory factory) {
        this.factory = factory;
    }

    public Account get(int accountId) throws SQLException {
        Account cached = cache.get(accountId);
        if (cached != null) {
            return cached;
        }
        Account loaded = load(accountId);
        Account previous = cache.putIfAbsent(accountId, loaded);
        return previous != null ? previous : loaded;
    }

    public int size() {
        return cache.size();
    }

    private Account load(int accountId) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, name, balance FROM accounts WHERE id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("unknown account " + accountId);
                }
                return new Account(rs.getInt("id"), rs.getString("name"), rs.getBigDecimal("balance"));
            }
        }
    }
}
