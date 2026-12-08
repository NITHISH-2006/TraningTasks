package day17.set1.order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDao {

    private final ConnectionFactory factory;

    public OrderDao(ConnectionFactory factory) {
        this.factory = factory;
    }

    public void create(Order order) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO orders(id, product_id, quantity, status) VALUES(?, ?, ?, ?)")) {
            ps.setInt(1, order.id());
            ps.setInt(2, order.productId());
            ps.setInt(3, order.quantity());
            ps.setString(4, order.status());
            ps.executeUpdate();
        }
    }

    public Optional<Order> findById(int id) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, product_id, quantity, status FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
                return Optional.empty();
            }
        }
    }

    public int updateStatus(int id, String status) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public List<Order> list() throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, product_id, quantity, status FROM orders ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(map(rs));
            }
        }
        return orders;
    }

    public List<OrderSummary> listSummary() throws SQLException {
        List<OrderSummary> rows = new ArrayList<>();
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, product, quantity, status, amount FROM vw_order_summary ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new OrderSummary(rs.getInt("id"), rs.getString("product"),
                        rs.getInt("quantity"), rs.getString("status"), rs.getBigDecimal("amount")));
            }
        }
        return rows;
    }

    private static Order map(ResultSet rs) throws SQLException {
        return new Order(rs.getInt("id"), rs.getInt("product_id"),
                rs.getInt("quantity"), rs.getString("status"));
    }
}
