
package com.ecommerce.dao;

import com.ecommerce.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderDAO {

    // Fetch product details and lock its row during the transaction.
    public Product getProductForOrder(Connection con, int productId)
            throws SQLException {

        String sql = "SELECT p.id, p.sku, p.name, p.description, " +
                "p.category_id, c.name AS category_name, p.price, " +
                "p.stock_qty, p.low_stock_threshold " +
                "FROM products p " +
                "JOIN categories c ON p.category_id = c.id " +
                "WHERE p.id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Product(
                            rs.getInt("id"),
                            rs.getString("sku"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getInt("category_id"),
                            rs.getString("category_name"),
                            rs.getBigDecimal("price"),
                            rs.getInt("stock_qty"),
                            rs.getInt("low_stock_threshold")
                    );
                }
            }
        }

        return null;
    }

    // Create the order and return its generated ID.
    public int createOrder(Connection con, int customerId,
                           BigDecimal totalAmount) throws SQLException {

        String sql = "INSERT INTO orders " +
                "(customer_id, total_amount, status) " +
                "VALUES (?, ?, 'PENDING')";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, customerId);
            ps.setBigDecimal(2, totalAmount);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Order creation failed.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Order ID could not be generated.");
    }

    // Deduct stock only when sufficient quantity is available.
    public boolean deductStock(Connection con, int productId, int quantity)
            throws SQLException {

        String sql = "UPDATE products " +
                "SET stock_qty = stock_qty - ? " +
                "WHERE id = ? AND stock_qty >= ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() == 1;
        }
    }

    // Save an order item with the purchase-time product name and price.
    public void insertOrderItem(Connection con, int orderId,
                                Product product, int quantity)
            throws SQLException {

        String sql = "INSERT INTO order_items " +
                "(order_id, product_id, product_name, quantity, " +
                "unit_price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";

        BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(quantity));

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, product.getId());
            ps.setString(3, product.getName());
            ps.setInt(4, quantity);
            ps.setBigDecimal(5, product.getPrice());
            ps.setBigDecimal(6, subtotal);

            ps.executeUpdate();
        }
    }

    // Insert payment using the SAME connection as the order transaction.
    public void insertPayment(Connection con, int orderId,
                              BigDecimal amount, String paymentMethod)
            throws SQLException {

        String paymentStatus = paymentMethod.equals("TEST")
                ? "SUCCESS" : "PENDING";

        String reference = paymentMethod + "-" + orderId;

        String sql = "INSERT INTO payments " +
                "(order_id, payment_method, payment_status, " +
                "amount, transaction_reference) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setString(2, paymentMethod);
            ps.setString(3, paymentStatus);
            ps.setBigDecimal(4, amount);
            ps.setString(5, reference);

            ps.executeUpdate();
        }
    }

    // Cancel an order and restore stock exactly once.
    public boolean cancelOrder(Connection con, int orderId)
            throws SQLException {

        String status = null;

        // Lock the order row to prevent simultaneous cancellations.
        String lockSql =
                "SELECT status FROM orders WHERE order_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(lockSql)) {
            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    status = rs.getString("status");
                }
            }
        }

        if (status == null) {
            throw new SQLException("Order not found.");
        }

        if ("CANCELLED".equalsIgnoreCase(status)) {
            return false;
        }

        if (!"PENDING".equalsIgnoreCase(status)
                && !"CONFIRMED".equalsIgnoreCase(status)) {
            throw new SQLException(
                    "Only PENDING or CONFIRMED orders can be cancelled.");
        }

        // Read all purchased products and quantities.
        String itemsSql =
                "SELECT product_id, quantity FROM order_items " +
                "WHERE order_id = ?";

        boolean hasItems = false;

        try (PreparedStatement ps = con.prepareStatement(itemsSql)) {
            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasItems = true;

                    int productId = rs.getInt("product_id");
                    int quantity = rs.getInt("quantity");

                    String restoreSql =
                            "UPDATE products SET stock_qty = stock_qty + ? " +
                            "WHERE id = ?";

                    try (PreparedStatement restore =
                                 con.prepareStatement(restoreSql)) {
                        restore.setInt(1, quantity);
                        restore.setInt(2, productId);

                        if (restore.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Could not restore stock for product "
                                            + productId);
                        }
                    }
                }
            }
        }

        if (!hasItems) {
            throw new SQLException(
                    "Order has no items. Cancellation aborted.");
        }

        // Mark cancelled only after stock restoration succeeds.
        String updateSql =
                "UPDATE orders SET status = 'CANCELLED' " +
                "WHERE order_id = ?";

        try (PreparedStatement ps = con.prepareStatement(updateSql)) {
            ps.setInt(1, orderId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Order cancellation failed.");
            }
        }

        return true;
    }

}
