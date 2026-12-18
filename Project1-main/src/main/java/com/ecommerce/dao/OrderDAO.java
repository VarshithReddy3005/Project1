package com.ecommerce.dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.util.CurrencyUtil;
import com.ecommerce.util.DatabaseConnection;

/**
 * Handles persistence for orders and order line items.
 */
public class OrderDAO {

    public boolean saveOrder(Connection conn, Order order) throws SQLException {
        if (conn == null || order == null) {
            return false;
        }
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return false;
        }

        ensureOrdersCurrencyColumn(conn);

        String sql = "INSERT INTO orders (order_number, customer_id, customer_username, recipient_name, " +
                     "street_address, city, postal_code, payment_method, payment_status, status, " +
                     "subtotal, discount_amount, total_amount, currency, coupon_code, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'INR', ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, order.getOrderNumber());
            if (order.getCustomerId() > 0) pstmt.setInt(2, order.getCustomerId()); else pstmt.setNull(2, java.sql.Types.INTEGER);
            pstmt.setString(3, order.getCustomerUsername());
            pstmt.setString(4, order.getRecipientName());
            pstmt.setString(5, order.getStreetAddress());
            pstmt.setString(6, order.getCity());
            pstmt.setString(7, order.getPostalCode());
            pstmt.setString(8, order.getPaymentMethod());
            pstmt.setString(9, order.getPaymentStatus());
            pstmt.setString(10, order.getStatus());
            pstmt.setInt(11, order.getSubtotal());
            pstmt.setInt(12, order.getDiscountAmount());
            pstmt.setInt(13, order.getTotalAmount());
            pstmt.setString(14, order.getCouponCode());
            pstmt.setTimestamp(15, Timestamp.valueOf(order.getCreatedAt()));

            int affected = pstmt.executeUpdate();
            if (affected == 0) return false;

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    order.setOrderId(generatedKeys.getInt(1));
                    return saveOrderItems(conn, order);
                }
            }
        }
        return false;
    }

    private boolean saveOrderItems(Connection conn, Order order) throws SQLException {
        List<OrderItem> items = order.getItems();
        if (items == null || items.isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO order_items (order_id, sku, product_name, size, color, quantity, unit_price, line_total) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                if (item == null) {
                    return false;
                }
                pstmt.setInt(1, order.getOrderId());
                pstmt.setString(2, item.getSku());
                pstmt.setString(3, item.getProductName());
                pstmt.setString(4, item.getSize());
                pstmt.setString(5, item.getColor());
                pstmt.setInt(6, item.getQuantity());
                pstmt.setInt(7, item.getUnitPrice());
                pstmt.setInt(8, item.getLineTotal());
                pstmt.addBatch();
            }
            int[] results = pstmt.executeBatch();
            if (results.length != items.size()) {
                return false;
            }
            for (int result : results) {
                if (result == Statement.EXECUTE_FAILED) {
                    return false;
                }
            }
            return true;
        }
    }

    public Order findByOrderNumber(String orderNumber) {
        String sql = "SELECT * FROM orders WHERE order_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, orderNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    loadOrderItems(conn, order);
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateStatus(String orderNumber, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateStatus(conn, orderNumber, status);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(Connection conn, String orderNumber, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_number = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, orderNumber);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateStatusAndPayment(String orderNumber, String status, String paymentStatus) {
        String sql = "UPDATE orders SET status = ?, payment_status = ? WHERE order_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, paymentStatus);
            pstmt.setString(3, orderNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Order> findAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_id DESC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureOrdersCurrencyColumn(conn);
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = mapResultSetToOrder(rs);
                    loadOrderItems(conn, order);
                    migrateLegacyOrderUsdIfNeeded(conn, order, rs);
                    list.add(order);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private void ensureOrdersCurrencyColumn(Connection conn) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        Set<String> cols = new LinkedHashSet<>();
        try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, "orders", null)) {
            while (rs.next()) cols.add(rs.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
        }
        if (!cols.contains("currency")) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE orders ADD COLUMN currency VARCHAR(10) NOT NULL DEFAULT 'INR'");
            }
        }
    }

    private void migrateLegacyOrderUsdIfNeeded(Connection conn, Order order, ResultSet rs) throws SQLException {
        String cur = null;
        try { cur = rs.getString("currency"); } catch (SQLException ignored) {}
        if (cur == null || "USD".equalsIgnoreCase(cur.trim())) {
            order.setSubtotal(CurrencyUtil.convertUsdToInr(order.getSubtotal()));
            order.setDiscountAmount(CurrencyUtil.convertUsdToInr(order.getDiscountAmount()));
            order.setTotalAmount(CurrencyUtil.convertUsdToInr(order.getTotalAmount()));
            try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE orders SET subtotal = ?, discount_amount = ?, total_amount = ?, currency = 'INR' WHERE order_id = ?")) {
                ps.setInt(1, order.getSubtotal());
                ps.setInt(2, order.getDiscountAmount());
                ps.setInt(3, order.getTotalAmount());
                ps.setInt(4, order.getOrderId());
                ps.executeUpdate();
            }
            for (OrderItem it : order.getItems()) {
                it.setUnitPrice(CurrencyUtil.convertUsdToInr(it.getUnitPrice()));
                it.setLineTotal(CurrencyUtil.convertUsdToInr(it.getLineTotal()));
                try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE order_items SET unit_price = ?, line_total = ? WHERE item_id = ?")) {
                    ps.setInt(1, it.getUnitPrice());
                    ps.setInt(2, it.getLineTotal());
                    ps.setInt(3, it.getItemId());
                    ps.executeUpdate();
                }
            }
        }
    }

    private void loadOrderItems(Connection conn, Order order) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, order.getOrderId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setSku(rs.getString("sku"));
                    item.setProductName(rs.getString("product_name"));
                    item.setSize(rs.getString("size"));
                    item.setColor(rs.getString("color"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getInt("unit_price"));
                    item.setLineTotal(rs.getInt("line_total"));
                    order.addItem(item);
                }
            }
        }
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setOrderNumber(rs.getString("order_number"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setCustomerUsername(rs.getString("customer_username"));
        o.setRecipientName(rs.getString("recipient_name"));
        o.setStreetAddress(rs.getString("street_address"));
        o.setCity(rs.getString("city"));
        o.setPostalCode(rs.getString("postal_code"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setStatus(rs.getString("status"));
        o.setSubtotal(rs.getInt("subtotal"));
        o.setDiscountAmount(rs.getInt("discount_amount"));
        o.setTotalAmount(rs.getInt("total_amount"));
        o.setCouponCode(rs.getString("coupon_code"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (createdAt != null) o.setCreatedAt(createdAt.toLocalDateTime());
        if (updatedAt != null) o.setUpdatedAt(updatedAt.toLocalDateTime());
        return o;
    }
}
