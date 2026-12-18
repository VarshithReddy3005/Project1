package com.ecommerce.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.util.DatabaseConnection;

/**
 * Handles transactional order placement and cancellation.
 */
public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Places an order atomically, decrementing stock.
     */
    public boolean placeOrder(Order order) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Validate and reduce stock
            for (OrderItem item : order.getItems()) {
                boolean success = productDAO.reduceStock(conn, item.getSku(), item.getSize(), item.getQuantity());
                if (!success) {
                    throw new InsufficientStockException("Insufficient stock for " + item.getProductName());
                }
            }

            // 2. Save order
            boolean orderSaved = orderDAO.saveOrder(conn, order);
            if (!orderSaved) throw new SQLException("Failed to save order");

            conn.commit(); // Transaction successful
            return true;

        } catch (InsufficientStockException e) {
            rollback(conn);
            System.err.println("[ERROR] Order rejected: " + e.getMessage());
            return false;
        } catch (SQLException e) {
            rollback(conn);
            e.printStackTrace();
            return false;
        } finally {
            closeConnection(conn);
        }
    }

    /**
     * Cancels an order, restoring stock.
     */
    public boolean cancelOrder(String orderNumber) {
        Order order = orderDAO.findByOrderNumber(orderNumber);
        if (order == null || "Cancelled".equalsIgnoreCase(order.getStatus())) return false;

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Restore stock
            for (OrderItem item : order.getItems()) {
                boolean restored = productDAO.restoreStock(conn, item.getSku(), item.getSize(), item.getQuantity());
                if (!restored) throw new SQLException("Failed to restore stock for " + item.getSku());
            }

            // 2. Update status
            boolean updated = orderDAO.updateStatus(conn, orderNumber, "Cancelled");
            if (!updated) throw new SQLException("Failed to update status");

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollback(conn);
            e.printStackTrace();
            return false;
        } finally {
            closeConnection(conn);
        }
    }

    private void rollback(Connection conn) {
        try { if (conn != null) conn.rollback(); } catch (SQLException e) { e.printStackTrace(); }
    }

    private void closeConnection(Connection conn) {
        try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
    }
}
