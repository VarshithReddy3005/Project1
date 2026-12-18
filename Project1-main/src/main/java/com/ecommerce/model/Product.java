package com.ecommerce.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Product entity persisted in MySQL ({@code products} + {@code product_size_stock}).
 * All monetary fields ({@code price}, {@code originalPrice}) are stored in INR.
 */
public class Product {
    public static final int MAX_PRICE_INR = 4999;

    private int productId;
    private String sku;
    private String name;
    private String brand = "NEXUS LUXE";
    private String description;
    private String category;
    private String subcategory;
    private String department;
    private String gender = "UNISEX";
    private String tags;
    private int price;
    private int originalPrice;
    private String currency = "INR";
    private int stockQty;
    private String badge;
    private boolean newArrival;
    private boolean trending;
    private boolean bestSeller;
    private String sizes = "S, M, L, XL";
    private String colors = "Burgundy, Ivory";
    private String specs;
    private String imagePath;
    private String galleryImages;
    private double rating = 4.8;
    private int reviewCount = 25;
    private boolean active = true;

    /** size -> quantity, mirroring UiMockStore.ProductItem.getSizeStock() */
    private final Map<String, Integer> sizeStock = new LinkedHashMap<>();

    public Product() {}

    public Product(String sku, String name, String description, String category, String department,
                   int price, int originalPrice, int stockQty) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.category = category;
        this.subcategory = category;
        this.department = department;
        this.price = Math.min(MAX_PRICE_INR, Math.max(0, price));
        this.originalPrice = Math.min(MAX_PRICE_INR, Math.max(0, originalPrice));
        this.stockQty = Math.max(0, stockQty);
        this.active = true;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = (brand == null || brand.trim().isEmpty()) ? "NEXUS LUXE" : brand.trim(); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSubcategory() { return subcategory != null && !subcategory.isEmpty() ? subcategory : category; }
    public void setSubcategory(String subcategory) { this.subcategory = subcategory; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public int getPrice() { return price; }
    public void setPrice(int price) {
        if (price >= 5000) {
            throw new IllegalArgumentException("Product price must be below ₹5,000.");
        }
        this.price = Math.max(0, price);
    }
    public int getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(int originalPrice) {
        if (originalPrice >= 5000) {
            throw new IllegalArgumentException("Original product price must be below ₹5,000.");
        }
        this.originalPrice = Math.max(0, originalPrice);
    }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = (currency == null || currency.trim().isEmpty()) ? "INR" : currency.trim(); }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = Math.max(0, stockQty); }
    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
    public boolean isNewArrival() { return newArrival; }
    public void setNewArrival(boolean newArrival) { this.newArrival = newArrival; }
    public boolean isTrending() { return trending; }
    public void setTrending(boolean trending) { this.trending = trending; }
    public boolean isBestSeller() { return bestSeller; }
    public void setBestSeller(boolean bestSeller) { this.bestSeller = bestSeller; }
    public String getSizes() { return sizes; }
    public void setSizes(String sizes) { this.sizes = sizes; }
    public String getColors() { return colors; }
    public void setColors(String colors) { this.colors = colors; }
    public String getSpecs() { return specs; }
    public void setSpecs(String specs) { this.specs = specs; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getGalleryImages() { return galleryImages; }
    public void setGalleryImages(String galleryImages) { this.galleryImages = galleryImages; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Map<String, Integer> getSizeStock() { return sizeStock; }
    public void setSizeStock(Map<String, Integer> updated) {
        this.sizeStock.clear();
        if (updated != null) this.sizeStock.putAll(updated);
    }
    public int getStockForSize(String size) {
        if (size == null) return stockQty;
        Integer v = sizeStock.get(size);
        return v != null ? v : stockQty;
    }
    public String getStockStatusLabel() {
        if (stockQty <= 0) return "OUT OF STOCK";
        if (stockQty <= 3) return "LOW STOCK";
        return "IN STOCK";
    }
}
