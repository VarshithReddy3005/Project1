
package com.ecommerce;

import com.ecommerce.service.OrderService;
import com.ecommerce.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collections;
import java.util.Map;

public class TestOrderTransaction {

    private static int getStock(int productId) throws Exception {
        String sql = "SELECT stock_qty FROM products WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_qty");
                }
            }
        }

        throw new Exception("Product not found.");
    }

    public static void main(String[] args) throws Exception {

        int customerId = 1;
        int productId = 2;
        int initialStock = getStock(productId);
        int orderId = 0;

        OrderService service = new OrderService();

        System.out.println("===== WEEK 3 ORDER TEST =====");
        System.out.println("Initial stock: " + initialStock);

        if (initialStock < 1) {
            throw new Exception("Insufficient test product stock.");
        }

        try {
            // 1. Place order.
            Map<Integer, Integer> cart =
                    Collections.singletonMap(productId, 1);

            orderId = service.placeOrder(customerId, cart, "COD");

            System.out.println("Order created: " + orderId);

            // 2. Verify stock deduction.
            int afterOrder = getStock(productId);
            System.out.println("Stock after order: " + afterOrder);

            if (afterOrder != initialStock - 1) {
                throw new Exception("Stock deduction verification failed.");
            }

            // 3. Verify order items and payment.
            try (Connection con = DatabaseConnection.getConnection()) {

                String sql =
                        "SELECT o.status, oi.quantity, p.payment_method, " +
                        "p.payment_status, p.amount " +
                        "FROM orders o " +
                        "JOIN order_items oi ON o.order_id = oi.order_id " +
                        "JOIN payments p ON o.order_id = p.order_id " +
                        "WHERE o.order_id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new Exception(
                                    "Order items or payment not found.");
                        }

                        System.out.println("Order status: "
                                + rs.getString("status"));
                        System.out.println("Quantity: "
                                + rs.getInt("quantity"));
                        System.out.println("Payment method: "
                                + rs.getString("payment_method"));
                        System.out.println("Payment status: "
                                + rs.getString("payment_status"));
                        System.out.println("Amount: "
                                + rs.getBigDecimal("amount"));
                    }
                }
            }

            // 4. Cancel order and restore stock.
            boolean cancelled = service.cancelOrder(orderId);

            System.out.println("First cancellation: " + cancelled);
            System.out.println("Stock after cancellation: "
                    + getStock(productId));

            if (!cancelled || getStock(productId) != initialStock) {
                throw new Exception("Stock restoration verification failed.");
            }

            // 5. Try cancelling again.
            boolean cancelledAgain = service.cancelOrder(orderId);

            System.out.println("Second cancellation: " + cancelledAgain);
            System.out.println("Final stock: " + getStock(productId));

            if (cancelledAgain || getStock(productId) != initialStock) {
                throw new Exception("Duplicate cancellation protection failed.");
            }

            System.out.println("\nALL ORDER TRANSACTION TESTS PASSED!");

        } finally {
            // Safety cleanup if an earlier verification fails.
            if (orderId > 0) {
                try {
                    service.cancelOrder(orderId);
                } catch (Exception e) {
                    System.err.println(
                            "Cleanup warning: " + e.getMessage());
                }
            }
        }
    }
}
