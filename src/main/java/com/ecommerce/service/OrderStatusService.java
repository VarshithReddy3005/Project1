
package com.ecommerce.service;

import com.ecommerce.dao.OrderStatusDAO;

public class OrderStatusService {

    private final OrderStatusDAO orderStatusDAO = new OrderStatusDAO();

    public boolean updateStatus(int orderId, String status) {

        if (orderId <= 0 || status == null) {
            return false;
        }

        String normalizedStatus = status.trim().toUpperCase();

        if (!normalizedStatus.equals("PENDING") &&
            !normalizedStatus.equals("CONFIRMED") &&
            !normalizedStatus.equals("SHIPPED") &&
            !normalizedStatus.equals("DELIVERED") &&
            !normalizedStatus.equals("CANCELLED")) {
            return false;
        }

        return orderStatusDAO.updateOrderStatus(orderId, normalizedStatus);
    }
}
