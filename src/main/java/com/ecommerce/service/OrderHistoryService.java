
package com.ecommerce.service;

import com.ecommerce.dao.OrderHistoryDAO;
import java.util.List;

public class OrderHistoryService {

    private final OrderHistoryDAO orderHistoryDAO = new OrderHistoryDAO();

    public List<String> getCustomerOrderHistory(int customerId) {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        return orderHistoryDAO.getOrderHistory(customerId);
    }
}
