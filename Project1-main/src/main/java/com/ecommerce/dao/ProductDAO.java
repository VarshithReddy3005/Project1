package com.ecommerce.dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.ecommerce.model.Product;
import com.ecommerce.util.CurrencyUtil;
import com.ecommerce.util.DatabaseConnection;

/**
 * Handles catalog and stock persistence in MySQL ({@code products} + {@code product_size_stock}).
 * Supports full CRUD, automatic schema evolution, one-time USD->INR migration without duplication,
 * and catalog seeding.
 */
public class ProductDAO {

    private static volatile boolean schemaChecked = false;

    /**
     * Ensures the {@code products} table has all extended catalog columns (idempotent).
     */
    public synchronized void ensureSchemaReady() {
        if (schemaChecked) return;
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureProductsColumns(conn);
            schemaChecked = true;
        } catch (SQLException ignored) {
        }
    }

    private void ensureProductsColumns(Connection conn) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        Set<String> cols = new LinkedHashSet<>();
        try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, "products", null)) {
            while (rs.next()) {
                cols.add(rs.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
            }
        }
        String[][] additions = {
            {"brand", "VARCHAR(100) NOT NULL DEFAULT 'NEXUS LUXE'"},
            {"subcategory", "VARCHAR(100)"},
            {"gender", "VARCHAR(30) DEFAULT 'UNISEX'"},
            {"tags", "TEXT"},
            {"currency", "VARCHAR(10) NOT NULL DEFAULT 'INR'"},
            {"badge", "VARCHAR(50)"},
            {"new_arrival", "BOOLEAN DEFAULT FALSE"},
            {"trending", "BOOLEAN DEFAULT FALSE"},
            {"best_seller", "BOOLEAN DEFAULT FALSE"},
            {"sizes", "VARCHAR(255) DEFAULT 'S, M, L, XL'"},
            {"colors", "VARCHAR(255) DEFAULT 'Burgundy, Ivory'"},
            {"specs", "TEXT"},
            {"image_path", "VARCHAR(500)"},
            {"gallery_images", "TEXT"},
            {"rating", "DOUBLE DEFAULT 4.8"},
            {"review_count", "INT DEFAULT 25"}
        };
        try (Statement stmt = conn.createStatement()) {
            for (String[] col : additions) {
                if (!cols.contains(col[0])) {
                    stmt.execute("ALTER TABLE products ADD COLUMN " + col[0] + " " + col[1]);
                }
            }
        }
    }

    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_id ASC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureProductsColumns(conn);
            schemaChecked = true;
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Product p = mapResultSetToProduct(rs);
                    loadSizeStock(conn, p);
                    migrateLegacyUsdIfNeeded(conn, p);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Product findBySku(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM products WHERE sku = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureProductsColumns(conn);
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, sku.trim());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Product p = mapResultSetToProduct(rs);
                        loadSizeStock(conn, p);
                        migrateLegacyUsdIfNeeded(conn, p);
                        return p;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Converts legacy USD rows stored in MySQL to INR exactly once and marks currency='INR'
     * so subsequent reads never perform duplicate conversion.
     */
    private void migrateLegacyUsdIfNeeded(Connection conn, Product p) throws SQLException {
        String cur = p.getCurrency();
        boolean legacyUsd = cur == null || "USD".equalsIgnoreCase(cur.trim());
        boolean overLimit = p.getPrice() >= 5000 || p.getOriginalPrice() >= 5000;
        if (legacyUsd || overLimit) {
            int inrPrice = legacyUsd ? CurrencyUtil.convertUsdToInr(p.getPrice()) : p.getPrice();
            int inrOrig = (p.getOriginalPrice() > 0 && legacyUsd)
                ? CurrencyUtil.convertUsdToInr(p.getOriginalPrice())
                : p.getOriginalPrice();
            inrPrice = Math.min(Product.MAX_PRICE_INR, Math.max(1, inrPrice));
            inrOrig = inrOrig > 0 ? Math.min(Product.MAX_PRICE_INR, inrOrig) : 0;
            p.setPrice(inrPrice);
            p.setOriginalPrice(inrOrig);
            p.setCurrency("INR");
            String upd = "UPDATE products SET price = ?, original_price = ?, currency = 'INR' WHERE sku = ?";
            try (PreparedStatement ps = conn.prepareStatement(upd)) {
                ps.setInt(1, inrPrice);
                ps.setInt(2, inrOrig);
                ps.setString(3, p.getSku());
                ps.executeUpdate();
            }
        }
    }

    public boolean saveProduct(Product product) {
        if (product == null || product.getSku() == null || product.getSku().trim().isEmpty()) {
            return false;
        }
        if (product.getPrice() <= 0 || product.getPrice() >= 5000 || product.getOriginalPrice() >= 5000) {
            return false;
        }
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            ensureProductsColumns(conn);
            conn.setAutoCommit(false);

            String sql = "INSERT INTO products (sku, name, brand, description, category, subcategory, department, gender, tags, " +
                         "price, original_price, currency, stock_qty, badge, new_arrival, trending, best_seller, sizes, colors, " +
                         "specs, image_path, gallery_images, rating, review_count, active) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'INR', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bindProductParams(ps, product);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    conn.rollback();
                    return false;
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) product.setProductId(keys.getInt(1));
                }
            }
            replaceSizeStock(conn, product);
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
        }
    }

    public boolean updateProduct(Product product) {
        if (product == null || product.getSku() == null || product.getSku().trim().isEmpty()) {
            return false;
        }
        if (product.getPrice() <= 0 || product.getPrice() >= 5000 || product.getOriginalPrice() >= 5000) {
            return false;
        }
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            ensureProductsColumns(conn);
            conn.setAutoCommit(false);

            String sql = "UPDATE products SET name = ?, brand = ?, description = ?, category = ?, subcategory = ?, " +
                         "department = ?, gender = ?, tags = ?, price = ?, original_price = ?, currency = 'INR', stock_qty = ?, " +
                         "badge = ?, new_arrival = ?, trending = ?, best_seller = ?, sizes = ?, colors = ?, specs = ?, " +
                         "image_path = ?, gallery_images = ?, rating = ?, review_count = ?, active = ? WHERE sku = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, product.getName());
                ps.setString(2, product.getBrand());
                ps.setString(3, product.getDescription());
                ps.setString(4, product.getCategory());
                ps.setString(5, product.getSubcategory());
                ps.setString(6, product.getDepartment());
                ps.setString(7, product.getGender());
                ps.setString(8, product.getTags());
                ps.setInt(9, product.getPrice());
                ps.setInt(10, product.getOriginalPrice());
                ps.setInt(11, product.getStockQty());
                ps.setString(12, product.getBadge());
                ps.setBoolean(13, product.isNewArrival());
                ps.setBoolean(14, product.isTrending());
                ps.setBoolean(15, product.isBestSeller());
                ps.setString(16, product.getSizes());
                ps.setString(17, product.getColors());
                ps.setString(18, product.getSpecs());
                ps.setString(19, product.getImagePath());
                ps.setString(20, product.getGalleryImages());
                ps.setDouble(21, product.getRating());
                ps.setInt(22, product.getReviewCount());
                ps.setBoolean(23, product.isActive());
                ps.setString(24, product.getSku().trim());
                ps.executeUpdate();
            }
            replaceSizeStock(conn, product);
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
        }
    }

    public boolean deleteProduct(String sku) {
        if (sku == null || sku.trim().isEmpty()) return false;
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE sku = ?")) {
                ps.setString(1, sku.trim());
                return ps.executeUpdate() > 0;
            } catch (SQLException fkEx) {
                // Referenced by order_items: preserve historical orders by soft-archiving
                try (PreparedStatement soft = conn.prepareStatement("UPDATE products SET active = FALSE WHERE sku = ?")) {
                    soft.setString(1, sku.trim());
                    return soft.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void seedMissingProducts(List<Product> products) {
        if (products == null || products.isEmpty()) return;
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureProductsColumns(conn);
            schemaChecked = true;
            Set<String> existingSkus = new LinkedHashSet<>();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT sku FROM products")) {
                while (rs.next()) {
                    existingSkus.add(rs.getString(1).toUpperCase(Locale.ROOT));
                }
            }
            for (Product p : products) {
                if (p.getSku() != null && !existingSkus.contains(p.getSku().toUpperCase(Locale.ROOT))) {
                    saveProduct(p);
                }
            }
            // Update existing seeded products whose stored price is >= 5000 or still marked USD
            String updSeed = "UPDATE products SET price = ?, original_price = ?, currency = 'INR' WHERE sku = ? AND (price >= 5000 OR original_price >= 5000 OR currency <> 'INR' OR currency IS NULL)";
            try (PreparedStatement ups = conn.prepareStatement(updSeed)) {
                for (Product p : products) {
                    if (p.getSku() != null) {
                        ups.setInt(1, p.getPrice());
                        ups.setInt(2, p.getOriginalPrice());
                        ups.setString(3, p.getSku().trim());
                        ups.addBatch();
                    }
                }
                ups.executeBatch();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void bindProductParams(PreparedStatement ps, Product product) throws SQLException {
        ps.setString(1, product.getSku().trim());
        ps.setString(2, product.getName());
        ps.setString(3, product.getBrand());
        ps.setString(4, product.getDescription());
        ps.setString(5, product.getCategory());
        ps.setString(6, product.getSubcategory());
        ps.setString(7, product.getDepartment());
        ps.setString(8, product.getGender());
        ps.setString(9, product.getTags());
        ps.setInt(10, product.getPrice());
        ps.setInt(11, product.getOriginalPrice());
        ps.setInt(12, product.getStockQty());
        ps.setString(13, product.getBadge());
        ps.setBoolean(14, product.isNewArrival());
        ps.setBoolean(15, product.isTrending());
        ps.setBoolean(16, product.isBestSeller());
        ps.setString(17, product.getSizes());
        ps.setString(18, product.getColors());
        ps.setString(19, product.getSpecs());
        ps.setString(20, product.getImagePath());
        ps.setString(21, product.getGalleryImages());
        ps.setDouble(22, product.getRating());
        ps.setInt(23, product.getReviewCount());
        ps.setBoolean(24, product.isActive());
    }

    private void replaceSizeStock(Connection conn, Product product) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM product_size_stock WHERE sku = ?")) {
            del.setString(1, product.getSku().trim());
            del.executeUpdate();
        }
        Map<String, Integer> map = product.getSizeStock();
        if (map.isEmpty()) {
            map.put("Standard", Math.max(0, product.getStockQty()));
        }
        String ins = "INSERT INTO product_size_stock (sku, size_name, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(ins)) {
            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                ps.setString(1, product.getSku().trim());
                ps.setString(2, entry.getKey());
                ps.setInt(3, Math.max(0, entry.getValue()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Decrements stock for a specific SKU and size within an existing transaction.
     * @return true if update succeeded
     */
    public boolean reduceStock(Connection conn, String sku, String size, int qty) throws SQLException {
        if (conn == null || sku == null || sku.trim().isEmpty()
                || size == null || size.trim().isEmpty() || qty <= 0) {
            return false;
        }

        // 1. Update size-wise stock
        String sizeSql = "UPDATE product_size_stock SET quantity = quantity - ? WHERE sku = ? AND size_name = ? AND quantity >= ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sizeSql)) {
            pstmt.setInt(1, qty);
            pstmt.setString(2, sku.trim());
            pstmt.setString(3, size.trim());
            pstmt.setInt(4, qty);
            int updated = pstmt.executeUpdate();
            if (updated == 0) return false;
        }

        // 2. Sync total quantity in products table
        String totalSql = "UPDATE products SET stock_qty = (SELECT COALESCE(SUM(quantity), 0) FROM product_size_stock WHERE sku = ?) WHERE sku = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(totalSql)) {
            pstmt.setString(1, sku.trim());
            pstmt.setString(2, sku.trim());
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Restores stock (e.g. on cancellation) within an existing transaction.
     */
    public boolean restoreStock(Connection conn, String sku, String size, int qty) throws SQLException {
        if (conn == null || sku == null || sku.trim().isEmpty()
                || size == null || size.trim().isEmpty() || qty <= 0) {
            return false;
        }

        String sizeSql = "UPDATE product_size_stock SET quantity = quantity + ? WHERE sku = ? AND size_name = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sizeSql)) {
            pstmt.setInt(1, qty);
            pstmt.setString(2, sku.trim());
            pstmt.setString(3, size.trim());
            if (pstmt.executeUpdate() == 0) return false;
        }
        String totalSql = "UPDATE products SET stock_qty = (SELECT COALESCE(SUM(quantity), 0) FROM product_size_stock WHERE sku = ?) WHERE sku = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(totalSql)) {
            pstmt.setString(1, sku.trim());
            pstmt.setString(2, sku.trim());
            return pstmt.executeUpdate() > 0;
        }
    }

    private void loadSizeStock(Connection conn, Product p) throws SQLException {
        String sql = "SELECT size_name, quantity FROM product_size_stock WHERE sku = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getSku());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    p.getSizeStock().put(rs.getString("size_name"), rs.getInt("quantity"));
                }
            }
        }
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product p = new Product(
            rs.getString("sku"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getString("category"),
            rs.getString("department"),
            rs.getInt("price"),
            rs.getInt("original_price"),
            rs.getInt("stock_qty")
        );
        p.setProductId(rs.getInt("product_id"));
        p.setActive(rs.getBoolean("active"));
        p.setBrand(safeString(rs, "brand", "NEXUS LUXE"));
        p.setSubcategory(safeString(rs, "subcategory", p.getCategory()));
        p.setGender(safeString(rs, "gender", "UNISEX"));
        p.setTags(safeString(rs, "tags", ""));
        p.setCurrency(safeString(rs, "currency", "INR"));
        p.setBadge(safeString(rs, "badge", "ATELIER"));
        p.setNewArrival(safeBoolean(rs, "new_arrival", false));
        p.setTrending(safeBoolean(rs, "trending", false));
        p.setBestSeller(safeBoolean(rs, "best_seller", false));
        p.setSizes(safeString(rs, "sizes", "S, M, L, XL"));
        p.setColors(safeString(rs, "colors", "Burgundy, Ivory"));
        p.setSpecs(safeString(rs, "specs", ""));
        p.setImagePath(safeString(rs, "image_path", null));
        p.setGalleryImages(safeString(rs, "gallery_images", ""));
        p.setRating(safeDouble(rs, "rating", 4.8));
        p.setReviewCount(safeInt(rs, "review_count", 25));
        return p;
    }

    private String safeString(ResultSet rs, String col, String fallback) {
        try {
            String val = rs.getString(col);
            return val != null ? val : fallback;
        } catch (SQLException e) {
            return fallback;
        }
    }

    private boolean safeBoolean(ResultSet rs, String col, boolean fallback) {
        try {
            return rs.getBoolean(col);
        } catch (SQLException e) {
            return fallback;
        }
    }

    private double safeDouble(ResultSet rs, String col, double fallback) {
        try {
            double v = rs.getDouble(col);
            return v > 0 ? v : fallback;
        } catch (SQLException e) {
            return fallback;
        }
    }

    private int safeInt(ResultSet rs, String col, int fallback) {
        try {
            return rs.getInt(col);
        } catch (SQLException e) {
            return fallback;
        }
    }
}
