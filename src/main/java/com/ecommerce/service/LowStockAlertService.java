
package com.ecommerce.service;

import com.ecommerce.dao.LowStockAlertDAO;
import com.ecommerce.model.Product;

import java.util.List;

public class LowStockAlertService {

    private final LowStockAlertDAO alertDAO = new LowStockAlertDAO();

    public List<Product> getLowStockAlerts() {
        return alertDAO.getLowStockProducts();
    }

    public boolean hasLowStockProducts() {
        return !getLowStockAlerts().isEmpty();
    }

    public String generateAlertMessage() {

        List<Product> products = getLowStockAlerts();

        if (products.isEmpty()) {
            return "All products have sufficient stock.";
        }

        StringBuilder message = new StringBuilder();
        message.append("LOW STOCK ALERTS\n\n");

        for (Product product : products) {
            message.append(product.getName())
                   .append(" - Only ")
                   .append(product.getStockQty())
                   .append(" units left (Threshold: ")
                   .append(product.getLowStockThreshold())
                   .append(")\n");
        }

        return message.toString();
    }
}
