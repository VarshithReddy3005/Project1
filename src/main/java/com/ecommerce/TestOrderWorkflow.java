
package com.ecommerce;

import com.ecommerce.service.OrderHistoryService;
import com.ecommerce.service.OrderStatusService;

public class TestOrderWorkflow {

    public static void main(String[] args) {

        int customerId = 1;
        int orderId = 1;

        OrderHistoryService historyService = new OrderHistoryService();
        OrderStatusService statusService = new OrderStatusService();

        System.out.println("===== ORDER HISTORY =====");

        System.out.println(
            historyService.getCustomerOrderHistory(customerId)
        );

        System.out.println("\n===== UPDATE ORDER STATUS =====");

        boolean updated = statusService.updateStatus(
    orderId, "CONFIRMED"
);

        System.out.println("Status updated: " + updated);

        System.out.println("\n===== UPDATED ORDER HISTORY =====");

        System.out.println(
            historyService.getCustomerOrderHistory(customerId)
        );
    }
}
