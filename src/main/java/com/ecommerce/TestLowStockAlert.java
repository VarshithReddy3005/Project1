
package com.ecommerce;

import com.ecommerce.service.LowStockAlertService;
import com.ecommerce.model.Product;
import java.util.List;

public class TestLowStockAlert {

    public static void main(String[] args) {

        LowStockAlertService service = new LowStockAlertService();

        List<Product> alerts = service.getLowStockAlerts();

        System.out.println("LOW STOCK ALERTS");
        System.out.println("----------------");

        for (Product p : alerts) {
            System.out.println(
                p.getName() +
                " | Stock: " + p.getStockQty() +
                " | Threshold: " + p.getLowStockThreshold()
            );
        }

        System.out.println("Total alerts: " + alerts.size());
    }
}
