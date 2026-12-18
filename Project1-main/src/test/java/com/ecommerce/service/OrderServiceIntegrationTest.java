package com.ecommerce.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.dao.UserDAO;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.util.DatabaseConnection;

/**
 * Integration test for Developer 3 backend requirements:
 * - Order placement persists order + order items
 * - Stock is decremented within a transaction
 * - Cancellation restores stock
 * - Insufficient stock blocks orders
 */
public class OrderServiceIntegrationTest {
    private static OrderService orderService = new OrderService();
    private static OrderDAO orderDAO = new OrderDAO();
    private static ProductDAO productDAO = new ProductDAO();
    private static final String TEST_ORDER_NUM = "NX-IT-" + (System.currentTimeMillis() % 1000000);
    private static final String TEST_FAIL_ORDER_NUM = "NX-ITF-" + (System.currentTimeMillis() % 1000000);

    public static void main(String[] args) {
        System.out.println("=== Developer 3: Order & Inventory Backend Integration Tests ===\n");

        testDatabaseConnectivity();
        testPlaceOrderAndStockReduction();
        testCancelOrderRestoresStock();
        testInsufficientStockBlocksOrder();
        testOrderDetailsPersisted();

        System.out.println("\n=== All Developer 3 integration tests completed ===");
    }

    private static void testDatabaseConnectivity() {
        System.out.print("[TEST 1] Database Connectivity: ");
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("PASSED (MySQL Connected)");
        } catch (SQLException e) {
            System.out.println("FAILED (" + e.getMessage() + ")");
            throw new RuntimeException(e);
        }
    }

    private static void testPlaceOrderAndStockReduction() {
        System.out.print("[TEST 2] Order Placement + Stock Reduction: ");
        Product product = productDAO.findBySku("NXW-101");
        if (product == null) {
            System.out.println("FAILED (product not found)");
            return;
        }
        int stockBefore = product.getStockQty();
        User customer = new UserDAO().findByUsername("alex_customer");
        int customerId = customer != null ? customer.getUserId() : 0;

        Order order = new Order(
            TEST_ORDER_NUM, customerId, "alex_customer", "Alex Mercer", "725 Fifth Avenue",
            "New York", "10022", "Cash on Delivery", "Confirmed", 285, 0, 285, ""
        );
        order.addItem(new OrderItem(1, "NXW-101", product.getName(), "M", "Burgundy", 1, 285));

        boolean result = orderService.placeOrder(order);
        Product after = productDAO.findBySku("NXW-101");

        boolean stockDecreased = after.getStockQty() == stockBefore - 1;
        boolean orderSaved = order.getOrderId() > 0;
        if (result && stockDecreased && orderSaved) {
            System.out.println("PASSED (Order saved, stock " + stockBefore + " -> " + after.getStockQty() + ")");
        } else {
            System.out.println("FAILED (result=" + result + ", stockBefore=" + stockBefore +
                ", stockAfter=" + after.getStockQty() + ", orderId=" + order.getOrderId() + ")");
        }
    }

    private static void testCancelOrderRestoresStock() {
        System.out.print("[TEST 3] Cancellation + Stock Restoration: ");
        Order order = orderDAO.findByOrderNumber(TEST_ORDER_NUM);
        if (order == null) {
            System.out.println("FAILED (order not found)");
            return;
        }
        int stockBefore = productDAO.findBySku("NXW-101").getStockQty();

        boolean cancelled = orderService.cancelOrder(TEST_ORDER_NUM);
        int stockAfter = productDAO.findBySku("NXW-101").getStockQty();
        Order updatedOrder = orderDAO.findByOrderNumber(TEST_ORDER_NUM);

        if (cancelled && stockAfter == stockBefore + 1 && "Cancelled".equals(updatedOrder.getStatus())) {
            System.out.println("PASSED (Stock restored " + stockBefore + " -> " + stockAfter + ", status Cancelled)");
        } else {
            System.out.println("FAILED (cancelled=" + cancelled + ", stockBefore=" + stockBefore +
                ", stockAfter=" + stockAfter + ", status=" + (updatedOrder != null ? updatedOrder.getStatus() : "null") + ")");
        }
    }

    private static void testInsufficientStockBlocksOrder() {
        System.out.print("[TEST 4] Insufficient Stock Prevention: ");
        Product product = productDAO.findBySku("NXW-101");
        int stock = product.getStockQty();
        int excessQty = stock + 100;
        User customer = new UserDAO().findByUsername("alex_customer");
        int customerId = customer != null ? customer.getUserId() : 0;

        Order order = new Order(
            TEST_FAIL_ORDER_NUM, customerId, "alex_customer", "Test User", "1 Test Street",
            "Test City", "12345", "Credit / Debit Card", "Confirmed",
            product.getPrice() * excessQty, 0, product.getPrice() * excessQty, ""
        );
        order.addItem(new OrderItem(2, product.getSku(), product.getName(), "M", "Red", excessQty, product.getPrice()));

        boolean result = orderService.placeOrder(order);
        Product after = productDAO.findBySku(product.getSku());

        boolean stockUnchanged = after.getStockQty() == stock;
        if (!result && stockUnchanged) {
            System.out.println("PASSED (Order rejected, stock unchanged at " + stock + ")");
        } else {
            System.out.println("FAILED (result=" + result + ", stockBefore=" + stock + ", stockAfter=" + after.getStockQty() + ")");
        }
    }

    private static void testOrderDetailsPersisted() {
        System.out.print("[TEST 5] Order Details Persistence: ");
        Order saved = orderDAO.findByOrderNumber(TEST_ORDER_NUM);
        if (saved != null && !saved.getItems().isEmpty() && saved.getTotalQuantity() == 1) {
            System.out.println("PASSED (Order #" + saved.getOrderNumber() + " total amount=" + saved.getTotalAmount() +
                ", items=" + saved.getItems().size() + ")");
        } else {
            System.out.println("FAILED (order not found or empty)");
        }
    }
}
