
package com.ecommerce.model;

import java.math.BigDecimal;

public class InvoiceItem {

    private String productName;
    private int quantity;
    private BigDecimal unitPrice;

    public InvoiceItem(String productName, int quantity,
                       BigDecimal unitPrice) {
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
