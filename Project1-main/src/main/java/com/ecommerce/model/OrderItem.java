package com.ecommerce.model;

/**
 * Single line item within an order, persisted in {@code order_items}.
 */
public class OrderItem {
    private int itemId;
    private int orderId;
    private String sku;
    private String productName;
    private String size;
    private String color;
    private int quantity;
    private int unitPrice;
    private int lineTotal;

    public OrderItem() {}

    public OrderItem(int orderId, String sku, String productName, String size, String color,
                     int quantity, int unitPrice) {
        this.orderId = orderId;
        this.sku = sku;
        this.productName = productName;
        this.size = size == null ? "Standard" : size;
        this.color = color == null ? "Burgundy" : color;
        this.quantity = Math.max(1, quantity);
        this.unitPrice = Math.max(0, unitPrice);
        this.lineTotal = this.unitPrice * this.quantity;
    }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }
    public int getUnitPrice() { return unitPrice; }
    public void setUnitPrice(int unitPrice) { this.unitPrice = Math.max(0, unitPrice); }
    public int getLineTotal() { return lineTotal; }
    public void setLineTotal(int lineTotal) { this.lineTotal = lineTotal; }
}
