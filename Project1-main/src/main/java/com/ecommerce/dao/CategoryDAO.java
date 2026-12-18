package com.ecommerce.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ecommerce.ui.customer.UiMockStore.CategoryRecord;
import com.ecommerce.util.DatabaseConnection;

/**
 * Handles persistence for categories in MySQL ({@code categories} table).
 */
public class CategoryDAO {

    public List<CategoryRecord> findAll() {
        List<CategoryRecord> list = new ArrayList<>();
        String sql = "SELECT category_id, name, description, gender, image_path, active FROM categories ORDER BY category_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new CategoryRecord(
                    rs.getString("category_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("gender"),
                    rs.getString("image_path"),
                    rs.getBoolean("active")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean saveCategory(CategoryRecord cat) {
        if (cat == null) return false;
        String sql = "INSERT INTO categories (category_id, name, description, gender, image_path, active) " +
                     "VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE " +
                     "name = VALUES(name), description = VALUES(description), gender = VALUES(gender), " +
                     "image_path = VALUES(image_path), active = VALUES(active)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cat.getId());
            ps.setString(2, cat.getName());
            ps.setString(3, cat.getDescription());
            ps.setString(4, cat.getGender());
            ps.setString(5, cat.getImagePath());
            ps.setBoolean(6, cat.isActive());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteCategory(String categoryId) {
        if (categoryId == null) return false;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM categories WHERE category_id = ?")) {
            ps.setString(1, categoryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void seedMissingCategories(List<CategoryRecord> defaults) {
        if (defaults == null || defaults.isEmpty()) return;
        try (Connection conn = DatabaseConnection.getConnection()) {
            Set<String> existing = new LinkedHashSet<>();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT category_id FROM categories")) {
                while (rs.next()) existing.add(rs.getString(1));
            }
            for (CategoryRecord c : defaults) {
                if (!existing.contains(c.getId())) {
                    saveCategory(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
