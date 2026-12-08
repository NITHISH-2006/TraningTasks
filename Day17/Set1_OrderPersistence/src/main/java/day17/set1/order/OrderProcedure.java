package day17.set1.order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class OrderProcedure {

    private OrderProcedure() {
    }

    public static int placeOrder(Connection conn, int orderId, int productId, int quantity) throws SQLException {
        int stock;
        try (PreparedStatement ps = conn.prepareStatement("SELECT stock FROM products WHERE id = ?")) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("unknown product " + productId);
                }
                stock = rs.getInt(1);
            }
        }
        if (stock < quantity) {
            throw new SQLException("insufficient stock: available " + stock + ", requested " + quantity);
        }
        try (PreparedStatement ps = conn.prepareStatement("UPDATE products SET stock = stock - ? WHERE id = ?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO orders(id, product_id, quantity, status) VALUES(?, ?, ?, 'PLACED')")) {
            ps.setInt(1, orderId);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        }
        return stock - quantity;
    }
}
