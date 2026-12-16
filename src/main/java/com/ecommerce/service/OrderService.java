
package com.ecommerce.service;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.model.Product;
import com.ecommerce.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();

    /**
     * Places an order using one database transaction.
     *
     * @param customerId customer placing the order
     * @param cart product ID -> quantity
     * @param paymentMethod COD or TEST
     * @return generated order ID
     */
    public int placeOrder(int customerId,
                          Map<Integer, Integer> cart,
                          String paymentMethod) {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty.");
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method is required.");
        }

        String method = paymentMethod.trim().toUpperCase();

        if (!method.equals("COD") && !method.equals("TEST")) {
            throw new IllegalArgumentException(
                    "Payment method must be COD or TEST.");
        }

        // Sort product IDs to acquire locks in a consistent order.
        Map<Integer, Integer> sortedCart = new TreeMap<Integer, Integer>(cart);

        for (Map.Entry<Integer, Integer> entry : sortedCart.entrySet()) {
            if (entry.getKey() == null || entry.getKey() <= 0
                    || entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid product ID or quantity.");
            }
        }

        Connection con = null;

        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false);

            Map<Integer, Product> products =
                    new LinkedHashMap<Integer, Product>();

            BigDecimal total = BigDecimal.ZERO;

            // Lock products and calculate total using database prices.
            for (Map.Entry<Integer, Integer> entry : sortedCart.entrySet()) {

                int productId = entry.getKey();
                int quantity = entry.getValue();

                Product product =
                        orderDAO.getProductForOrder(con, productId);

                if (product == null) {
                    throw new SQLException(
                            "Product not found: " + productId);
                }

                if (product.getPrice() == null
                        || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new SQLException(
                            "Invalid price for product: " + productId);
                }

                if (product.getStockQty() < quantity) {
                    throw new SQLException(
                            "Insufficient stock for: " + product.getName());
                }

                products.put(productId, product);

                BigDecimal subtotal = product.getPrice()
                        .multiply(BigDecimal.valueOf(quantity));

                total = total.add(subtotal);
            }

            // Create order.
            int orderId = orderDAO.createOrder(con, customerId, total);

            // Deduct stock and insert order items.
            for (Map.Entry<Integer, Integer> entry : sortedCart.entrySet()) {

                int productId = entry.getKey();
                int quantity = entry.getValue();

                Product product = products.get(productId);

                if (!orderDAO.deductStock(con, productId, quantity)) {
                    throw new SQLException(
                            "Stock deduction failed for: " +
                                    product.getName());
                }

                orderDAO.insertOrderItem(
                        con, orderId, product, quantity);
            }

            // Insert payment within the same transaction.
            orderDAO.insertPayment(
                    con, orderId, total, method);

            // Commit only when every operation succeeds.
            con.commit();

            return orderId;

        } catch (Exception e) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }

            throw new IllegalStateException(
                    "Order placement failed: " + e.getMessage(), e);

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    System.err.println(
                            "Database connection closing failed: "
                                    + e.getMessage());
                }
            }
        }
    }

    // Cancel an order and restore its stock in one transaction.
    public boolean cancelOrder(int orderId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                boolean cancelled = orderDAO.cancelOrder(con, orderId);

                if (!cancelled) {
                    con.rollback();
                    return false;
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();

                throw new IllegalStateException(
                        "Order cancellation failed: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Database error during cancellation: " + e.getMessage(),
                    e);
        }
    }

}
