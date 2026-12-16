
package com.ecommerce.dao;

import com.ecommerce.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryDAO {

    public List<String> getOrderHistory(int customerId) {

        List<String> orders = new ArrayList<>();

        String sql = "SELECT order_id, created_at, total_amount, status " +
             "FROM orders WHERE customer_id = ? ORDER BY created_at DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                   String order = "Order ID: " + rs.getInt("order_id")
        + " | Date: " + rs.getTimestamp("created_at")
        + " | Amount: " + rs.getBigDecimal("total_amount")
        + " | Status: " + rs.getString("status");

                    orders.add(order);
                }
            }

        } catch (SQLException e) {
            System.err.println("Order history error: " + e.getMessage());
        }

        return orders;
    }
}
