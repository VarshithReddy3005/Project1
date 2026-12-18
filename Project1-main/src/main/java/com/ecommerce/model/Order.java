package com.ecommerce.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order entity persisted in MySQL.
 * Mirrors {@code com.ecommerce.ui.customer.UiMockStore.OrderPreview} so the
 * existing Swing UI can be backed by the database without changing its view models.
 */
public class Order {
    private int orderId;
    private String orderNumber;
    private int customerId;
    private String customerUsername;
    private String recipientName;
    private String streetAddress;
    private String city;
    private String postalCode;
    private String paymentMethod;   // Credit / Debit Card, UPI / Digital Wallet, Cash on Delivery
    private String paymentStatus;   // Paid, Pending, Refunded
    private String status;          // Pending, Confirmed, Processing, Shipped, Delivered, Cancelled
    private int subtotal;
    private int discountAmount;
    private int totalAmount;
    private String couponCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private final List<OrderItem> items = new ArrayList<>();

    public Order() {}

    public Order(String orderNumber, int customerId, String customerUsername,
                 String recipientName, String streetAddress, String city, String postalCode,
                 String paymentMethod, String status, int subtotal, int discountAmount,
                 int totalAmount, String couponCode) {
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.customerUsername = customerUsername;
        this.recipientName = recipientName;
        this.streetAddress = streetAddress;
        this.city = city;
        this.postalCode = postalCode;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "Cash on Delivery".equalsIgnoreCase(paymentMethod) ? "Pending" : "Paid";
        this.status = status;
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.couponCode = couponCode == null ? "" : couponCode;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // --- getters / setters ---
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getSubtotal() { return subtotal; }
    public void setSubtotal(int subtotal) { this.subtotal = subtotal; }
    public int getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(int discountAmount) { this.discountAmount = discountAmount; }
    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode == null ? "" : couponCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<OrderItem> getItems() { return items; }
    public void addItem(OrderItem item) { items.add(item); }

    public int getTotalQuantity() {
        int q = 0;
        for (OrderItem item : items) q += item.getQuantity();
        return Math.max(1, q);
    }

    public String getItemsSummary() {
        if (items.isEmpty()) return "Curated Fashion Order";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            OrderItem it = items.get(i);
            sb.append(it.getQuantity()).append("x ").append(it.getProductName());
        }
        return sb.toString();
    }
}
