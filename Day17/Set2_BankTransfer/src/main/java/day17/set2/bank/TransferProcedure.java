package day17.set2.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class TransferProcedure {

    private TransferProcedure() {
    }

    public static BigDecimal transfer(Connection conn, int fromId, int toId, BigDecimal amount) throws SQLException {
        if (amount == null || amount.signum() <= 0) {
            throw new SQLException("amount must be positive");
        }
        BigDecimal balance;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT balance FROM accounts WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, fromId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("unknown source account " + fromId);
                }
                balance = rs.getBigDecimal(1);
            }
        }
        if (balance.compareTo(amount) < 0) {
            throw new SQLException("insufficient funds: balance " + balance + ", requested " + amount);
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE id = ?")) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, fromId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE id = ?")) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, toId);
            int updated = ps.executeUpdate();
            if (updated != 1) {
                throw new SQLException("unknown destination account " + toId);
            }
        }
        return balance.subtract(amount);
    }
}
