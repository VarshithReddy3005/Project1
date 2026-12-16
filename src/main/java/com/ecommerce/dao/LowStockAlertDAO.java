
package com.ecommerce.dao;

import com.ecommerce.model.Product;
import com.ecommerce.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LowStockAlertDAO {

    public List<Product> getLowStockProducts() {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p " +
                "JOIN categories c ON p.category_id = c.id " +
                "WHERE p.stock_qty <= p.low_stock_threshold " +
                "ORDER BY p.stock_qty ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("id"),
                        rs.getString("sku"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock_qty"),
                        rs.getInt("low_stock_threshold")
                );

                products.add(product);
            }

        } catch (SQLException e) {
            System.err.println("Low-stock alert error: " + e.getMessage());
        }

        return products;
    }
}
