package day17.set2.bank;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class TransferService {

    private final ConnectionFactory factory;

    public TransferService(ConnectionFactory factory) {
        this.factory = factory;
    }

    public BigDecimal transferWithTransaction(int fromId, int toId, BigDecimal amount) throws SQLException {
        try (Connection conn = factory.open()) {
            conn.setAutoCommit(false);
            try {
                debit(conn, fromId, amount);
                credit(conn, toId, amount);
                conn.commit();
                return balanceOf(conn, fromId);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public BigDecimal transferViaProcedure(int fromId, int toId, BigDecimal amount)
            throws TransferFailedException {
        try (Connection conn = factory.open()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall("{? = call SP_TRANSFER(?, ?, ?)}")) {
                cs.registerOutParameter(1, Types.DECIMAL);
                cs.setInt(2, fromId);
                cs.setInt(3, toId);
                cs.setBigDecimal(4, amount);
                cs.execute();
                BigDecimal remaining = cs.getBigDecimal(1);
                conn.commit();
                return remaining;
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackFailure) {
                    ex.addSuppressed(rollbackFailure);
                }
                throw new TransferFailedException(
                        "transfer " + fromId + " -> " + toId + " of " + amount + " failed: " + ex.getMessage(), ex);
            }
        } catch (SQLException ex) {
            throw new TransferFailedException("could not open connection: " + ex.getMessage(), ex);
        }
    }

    public BigDecimal balanceOf(int accountId) throws SQLException {
        try (Connection conn = factory.open()) {
            return balanceOf(conn, accountId);
        }
    }

    private void debit(Connection conn, int accountId, BigDecimal amount) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE id = ? AND balance >= ?")) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            ps.setBigDecimal(3, amount);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("debit failed: insufficient funds or unknown account " + accountId);
            }
        }
    }

    private void credit(Connection conn, int accountId, BigDecimal amount) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE id = ?")) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("credit failed: unknown account " + accountId);
            }
        }
    }

    private BigDecimal balanceOf(Connection conn, int accountId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT balance FROM accounts WHERE id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("unknown account " + accountId);
                }
                return rs.getBigDecimal(1);
            }
        }
    }
}
