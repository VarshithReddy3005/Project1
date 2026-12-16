
package com.ecommerce;

import com.ecommerce.service.OrderService;
import com.ecommerce.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collections;

public class TestInsufficientStock {

    public static void main(String[] args) throws Exception {

        int stockBefore;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT stock_qty FROM products WHERE id = 2");
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            stockBefore = rs.getInt(1);
        }

        try {
            new OrderService().placeOrder(
                    1, Collections.singletonMap(2, 999), "COD");

            throw new RuntimeException(
                    "FAIL: Oversized order was accepted.");

        } catch (IllegalStateException e) {
            System.out.println("Order correctly rejected.");
        }

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT stock_qty FROM products WHERE id = 2");
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            int stockAfter = rs.getInt(1);

            System.out.println("Stock before: " + stockBefore);
            System.out.println("Stock after: " + stockAfter);

            if (stockBefore != stockAfter) {
                throw new RuntimeException("FAIL: Stock was changed.");
            }
        }

        System.out.println("INSUFFICIENT STOCK TEST PASSED!");
    }
}
