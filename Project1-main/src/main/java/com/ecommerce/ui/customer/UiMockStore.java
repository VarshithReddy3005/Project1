package com.ecommerce.ui.customer;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import com.ecommerce.dao.CategoryDAO;
import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.OrderService;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.util.CurrencyUtil;
import com.ecommerce.util.DatabaseConnection;

/**
 * Central Storefront & Admin Catalog Store for NEXUS LUXE.
 * Stores all monetary prices in INR (converted once from legacy USD using CurrencyUtil)
 * and synchronizes seamlessly with MySQL when database connectivity is active.
 */
public final class UiMockStore {

    private static final UiMockStore INSTANCE = new UiMockStore();

    private static final Map<String, String> IMAGE_BY_SKU = new HashMap<>();
    private static final Map<String, List<String>> GALLERY_BY_SKU = new HashMap<>();

    public static final List<String> STORE_CATEGORIES = Collections.unmodifiableList(Arrays.asList(
        "All Categories",
        "Men's Fashion",
        "Women's Fashion",
        "Shirts & T-Shirts",
        "Dresses & Kurtis",
        "Jeans & Trousers",
        "Jackets & Hoodies",
        "Shoes & Sneakers",
        "Handbags",
        "Watches",
        "Sunglasses",
        "Fashion Accessories",
        "Traditional Wear",
        "Men's Shirts",
        "Women's Dresses",
        "T-Shirts",
        "Accessories",
        "Casual Wear",
        "Luxury Fashion"
    ));

    static {
        // --- EXISTING 33 PRODUCTS (PRESERVED) ---
        // Women's Fashion
        reg("NXW-101", "/images/women/nxw_101_dress.jpg", "/images/banners/banner_women.jpg", "/images/banners/hero_seasonal.jpg");
        reg("NXW-102", "/images/women/nxw_102_saree.jpg", "/images/women/nxw_103_kurti.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-103", "/images/women/nxw_103_kurti.jpg", "/images/women/nxw_102_saree.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-104", "/images/women/nxw_104_coord.jpg", "/images/women/nxw_106_shirt.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-105", "/images/women/nxw_105_skirt.jpg", "/images/gallery/dj_skirt_leather.jpg", "/images/women/nxw_101_dress.jpg");
        reg("NXW-106", "/images/women/nxw_106_shirt.jpg", "/images/women/nxw_104_coord.jpg", "/images/women/nxw_108_jeans.jpg");
        reg("NXW-107", "/images/women/nxw_107_coat.jpg", "/images/gallery/fs_women_coat.jpg", "/images/gallery/fs_women_biker.jpg", "/images/banners/banner_trending.jpg");
        reg("NXW-108", "/images/women/nxw_108_jeans.jpg", "/images/women/nxw_106_shirt.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-109", "/images/women/nxw_109_jumpsuit.jpg", "/images/women/nxw_104_coord.jpg", "/images/banners/hero_seasonal.jpg");
        reg("NXW-110", "/images/women/nxw_110_activewear.jpg", "/images/women/nxw_109_jumpsuit.jpg", "/images/banners/banner_trending.jpg");

        // Men's Fashion
        reg("NXM-201", "/images/men/nxm_201_blazer.jpg", "/images/gallery/nxm_201_g2.jpg", "/images/banners/banner_men.jpg");
        reg("NXM-202", "/images/men/nxm_202_suit.jpg", "/images/gallery/nxm_202_g2.jpg", "/images/banners/banner_men.jpg", "/images/banners/hero_seasonal.jpg");
        reg("NXM-203", "/images/men/nxm_203_formal_shirt.jpg", "/images/gallery/nxm_203_g2.jpg", "/images/gallery/fs_men_slimshirt.jpg");
        reg("NXM-204", "/images/men/nxm_204_casual_shirt.jpg", "/images/gallery/nxm_204_g2.jpg", "/images/gallery/nxm_204_g3.jpg");
        reg("NXM-205", "/images/men/nxm_205_kurta.jpg", "/images/gallery/nxm_205_g2.jpg", "/images/gallery/nxm_205_g3.jpg");
        reg("NXM-206", "/images/men/nxm_206_hoodie.jpg", "/images/gallery/nxm_206_g2.jpg", "/images/gallery/fs_men_slimshirt.jpg");
        reg("NXM-207", "/images/men/nxm_207_jacket.jpg", "/images/banners/banner_men.jpg", "/images/banners/banner_trending.jpg");
        reg("NXM-208", "/images/men/nxm_208_chinos.jpg", "/images/gallery/nxm_208_g2.jpg", "/images/men/nxm_201_blazer.jpg");
        reg("NXM-209", "/images/men/nxm_209_jeans.jpg", "/images/gallery/nxm_209_g2.jpg", "/images/men/nxm_204_casual_shirt.jpg");
        reg("NXM-210", "/images/men/nxm_210_tshirt.jpg", "/images/gallery/fs_men_slimshirt.jpg", "/images/men/nxm_206_hoodie.jpg");

        // Footwear
        reg("NXF-301", "/images/footwear/nxf_301_heels.jpg", "/images/gallery/nxf_301_g2.jpg", "/images/gallery/nxf_301_g3.jpg");
        reg("NXF-302", "/images/footwear/nxf_302_sneakers.jpg", "/images/gallery/nxf_302_g2.jpg", "/images/gallery/nxf_302_g3.jpg", "/images/banners/banner_footwear.jpg");
        reg("NXF-303", "/images/footwear/nxf_303_formal.jpg", "/images/gallery/nxf_303_g2.jpg", "/images/gallery/nxf_303_g3.jpg");
        reg("NXF-304", "/images/footwear/nxf_304_boots.jpg", "/images/gallery/nxf_304_g2.jpg", "/images/banners/banner_footwear.jpg");
        reg("NXF-305", "/images/footwear/nxf_305_sandals.jpg", "/images/gallery/nxf_305_g2.jpg", "/images/gallery/nxf_305_g3.jpg");
        reg("NXF-306", "/images/footwear/nxf_306_sports.jpg", "/images/gallery/nxf_306_g2.jpg", "/images/gallery/nxf_306_g3.jpg");

        // Accessories
        reg("NXA-401", "/images/accessories/nxa_401_handbag.jpg", "/images/gallery/nxa_401_g2.jpg", "/images/gallery/nxa_401_g3.jpg");
        reg("NXA-402", "/images/accessories/nxa_402_watch.jpg", "/images/gallery/nxa_402_g2.jpg", "/images/gallery/nxa_402_g3.jpg");
        reg("NXA-403", "/images/accessories/nxa_403_sunglasses.jpg", "/images/gallery/nxa_403_g2.jpg", "/images/gallery/nxa_403_g3.jpg");
        reg("NXA-404", "/images/accessories/nxa_404_jewelry.jpg", "/images/gallery/nxa_404_g2.jpg", "/images/gallery/nxa_404_g3.jpg");
        reg("NXA-405", "/images/accessories/nxa_405_scarf.jpg", "/images/banners/banner_trending.jpg", "/images/women/nxw_107_coat.jpg");
        reg("NXA-406", "/images/accessories/nxa_406_belt.jpg", "/images/men/nxm_202_suit.jpg", "/images/footwear/nxf_303_formal.jpg");
        reg("NXA-407", "/images/accessories/nxa_407_perfume.jpg", "/images/gallery/dj_perfume_dior.jpg", "/images/banners/hero_seasonal.jpg");

        // --- 48 NEW FASHION PRODUCTS ---
        // Women's New Collection
        reg("NXW-111", "/images/women/nxw_112_champagne_dress.jpg", "/images/women/nxw_101_dress.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-112", "/images/women/nxw_112_corset_dress.jpg", "/images/women/nxw_105_skirt.jpg", "/images/women/nxw_101_dress.jpg");
        reg("NXW-113", "/images/gallery/dj_skirt_leather.jpg", "/images/women/nxw_105_skirt.jpg", "/images/gallery/fs_women_biker.jpg");
        reg("NXW-114", "/images/gallery/fs_women_biker.jpg", "/images/women/nxw_107_coat.jpg", "/images/banners/banner_trending.jpg");
        reg("NXW-115", "/images/women/nxw_115_cashmere_sweater.jpg", "/images/women/nxw_107_coat.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-116", "/images/gallery/fs_women_coat.jpg", "/images/women/nxw_107_coat.jpg", "/images/banners/hero_seasonal.jpg");
        reg("NXW-117", "/images/women/nxw_117_bridal_saree.jpg", "/images/women/nxw_102_saree.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-118", "/images/women/nxw_118_festive_kurta.jpg", "/images/women/nxw_103_kurti.jpg", "/images/banners/hero_seasonal.jpg");
        reg("NXW-119", "/images/women/nxw_119_oxford_shirt.jpg", "/images/women/nxw_106_shirt.jpg", "/images/women/nxw_104_coord.jpg");
        reg("NXW-120", "/images/women/nxw_108_jeans.jpg", "/images/women/nxw_115_cashmere_sweater.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-121", "/images/women/nxw_121_wrap_dress.jpg", "/images/women/nxw_112_champagne_dress.jpg", "/images/banners/banner_trending.jpg");
        reg("NXW-122", "/images/women/nxw_122_tweed_coord.jpg", "/images/women/nxw_104_coord.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-123", "/images/women/nxw_123_halter_maxi.jpg", "/images/women/nxw_112_champagne_dress.jpg", "/images/banners/hero_seasonal.jpg");
        reg("NXW-124", "/images/women/nxw_124_lounge_set.jpg", "/images/women/nxw_108_jeans.jpg", "/images/banners/banner_trending.jpg");

        // Men's New Collection
        reg("NXM-211", "/images/men/nxm_211_polo_tshirt.jpg", "/images/men/nxm_210_tshirt.jpg", "/images/banners/banner_men.jpg");
        reg("NXM-212", "/images/men/nxm_215_leather_jacket.jpg", "/images/men/nxm_207_jacket.jpg", "/images/banners/banner_men.jpg");
        reg("NXM-213", "/images/gallery/nxm_205_g2.jpg", "/images/men/nxm_205_kurta.jpg", "/images/gallery/nxm_205_g3.jpg");
        reg("NXM-214", "/images/gallery/nxm_205_g3.jpg", "/images/men/nxm_205_kurta.jpg", "/images/gallery/nxm_205_g2.jpg");
        reg("NXM-215", "/images/gallery/fs_men_slimshirt.jpg", "/images/men/nxm_203_formal_shirt.jpg", "/images/gallery/nxm_203_g2.jpg");
        reg("NXM-216", "/images/gallery/nxm_203_g2.jpg", "/images/men/nxm_203_formal_shirt.jpg", "/images/gallery/fs_men_slimshirt.jpg");
        reg("NXM-217", "/images/gallery/nxm_204_g2.jpg", "/images/men/nxm_204_casual_shirt.jpg", "/images/gallery/nxm_204_g3.jpg");
        reg("NXM-218", "/images/gallery/nxm_204_g3.jpg", "/images/men/nxm_204_casual_shirt.jpg", "/images/gallery/nxm_204_g2.jpg");
        reg("NXM-219", "/images/gallery/nxm_206_g2.jpg", "/images/men/nxm_206_hoodie.jpg", "/images/men/nxm_210_tshirt.jpg");
        reg("NXM-220", "/images/gallery/nxm_208_g2.jpg", "/images/men/nxm_208_chinos.jpg", "/images/men/nxm_201_blazer.jpg");
        reg("NXM-221", "/images/gallery/nxm_209_g2.jpg", "/images/men/nxm_209_jeans.jpg", "/images/men/nxm_211_polo_tshirt.jpg");
        reg("NXM-222", "/images/gallery/nxm_201_g2.jpg", "/images/men/nxm_201_blazer.jpg", "/images/gallery/nxm_202_g2.jpg");
        reg("NXM-223", "/images/gallery/nxm_202_g2.jpg", "/images/men/nxm_202_suit.jpg", "/images/banners/banner_men.jpg");
        reg("NXM-224", "/images/men/nxm_224_tshirt_trio.jpg", "/images/men/nxm_210_tshirt.jpg", "/images/men/nxm_211_polo_tshirt.jpg");

        // Footwear New Collection
        reg("NXF-307", "/images/gallery/nxf_302_g2.jpg", "/images/footwear/nxf_302_sneakers.jpg", "/images/gallery/nxf_302_g3.jpg");
        reg("NXF-308", "/images/gallery/nxf_302_g3.jpg", "/images/footwear/nxf_302_sneakers.jpg", "/images/banners/banner_footwear.jpg");
        reg("NXF-309", "/images/gallery/nxf_303_g2.jpg", "/images/footwear/nxf_303_formal.jpg", "/images/gallery/nxf_303_g3.jpg");
        reg("NXF-310", "/images/gallery/nxf_303_g3.jpg", "/images/footwear/nxf_303_formal.jpg", "/images/gallery/nxf_303_g2.jpg");
        reg("NXF-311", "/images/gallery/nxf_304_g2.jpg", "/images/footwear/nxf_304_boots.jpg", "/images/banners/banner_footwear.jpg");
        reg("NXF-312", "/images/gallery/nxf_301_g2.jpg", "/images/footwear/nxf_301_heels.jpg", "/images/gallery/nxf_301_g3.jpg");
        reg("NXF-313", "/images/gallery/nxf_305_g2.jpg", "/images/footwear/nxf_305_sandals.jpg", "/images/gallery/nxf_305_g3.jpg");
        reg("NXF-314", "/images/gallery/nxf_306_g2.jpg", "/images/footwear/nxf_306_sports.jpg", "/images/gallery/nxf_306_g3.jpg");

        // Handbags, Watches, Sunglasses & Accessories New Collection
        reg("NXA-408", "/images/accessories/nxa_408_crossbody.jpg", "/images/accessories/nxa_401_handbag.jpg", "/images/gallery/nxa_401_g2.jpg");
        reg("NXA-409", "/images/accessories/nxa_409_chronograph.jpg", "/images/accessories/nxa_402_watch.jpg", "/images/gallery/nxa_402_g2.jpg");
        reg("NXA-410", "/images/gallery/nxa_401_g2.jpg", "/images/accessories/nxa_401_handbag.jpg", "/images/gallery/nxa_401_g3.jpg");
        reg("NXA-411", "/images/gallery/nxa_401_g3.jpg", "/images/accessories/nxa_408_crossbody.jpg", "/images/accessories/nxa_401_handbag.jpg");
        reg("NXA-412", "/images/gallery/nxa_402_g2.jpg", "/images/accessories/nxa_402_watch.jpg", "/images/gallery/nxa_402_g3.jpg");
        reg("NXA-413", "/images/gallery/nxa_402_g3.jpg", "/images/accessories/nxa_409_chronograph.jpg", "/images/accessories/nxa_402_watch.jpg");
        reg("NXA-414", "/images/gallery/nxa_403_g2.jpg", "/images/accessories/nxa_403_sunglasses.jpg", "/images/gallery/nxa_403_g3.jpg");
        reg("NXA-415", "/images/gallery/nxa_403_g3.jpg", "/images/accessories/nxa_403_sunglasses.jpg", "/images/gallery/nxa_403_g2.jpg");
        reg("NXA-416", "/images/gallery/nxa_404_g2.jpg", "/images/accessories/nxa_404_jewelry.jpg", "/images/gallery/nxa_404_g3.jpg");
        reg("NXA-417", "/images/gallery/nxa_404_g3.jpg", "/images/accessories/nxa_404_jewelry.jpg", "/images/gallery/nxa_404_g2.jpg");
        reg("NXA-418", "/images/gallery/dj_perfume_dior.jpg", "/images/accessories/nxa_407_perfume.jpg", "/images/accessories/nxa_419_noir_oud.jpg");
        reg("NXA-419", "/images/accessories/nxa_419_noir_oud.jpg", "/images/accessories/nxa_407_perfume.jpg", "/images/gallery/dj_perfume_dior.jpg");

        // --- ADDITIONAL CURATED PRODUCTS (UNIQUE IMAGES) ---
        reg("NXW-125", "/images/women/nxw_125_cashmere_skirt.jpg", "/images/women/nxw_105_skirt.jpg", "/images/banners/banner_women.jpg");
        reg("NXW-126", "/images/women/nxw_126_bow_blouse.jpg", "/images/women/nxw_106_shirt.jpg", "/images/banners/banner_women.jpg");
        reg("NXM-225", "/images/men/nxm_227_navy_blazer.jpg", "/images/men/nxm_201_blazer.jpg", "/images/banners/banner_men.jpg");
        reg("NXF-315", "/images/gallery/nxf_301_g3.jpg", "/images/footwear/nxf_301_heels.jpg", "/images/banners/banner_footwear.jpg");
        reg("NXF-316", "/images/gallery/nxf_305_g3.jpg", "/images/footwear/nxf_301_heels.jpg", "/images/banners/banner_footwear.jpg");
        reg("NXF-317", "/images/gallery/nxf_306_g3.jpg", "/images/footwear/nxf_302_sneakers.jpg", "/images/banners/banner_footwear.jpg");
    }

    private static void reg(String sku, String primary, String... extras) {
        IMAGE_BY_SKU.put(sku, primary);
        List<String> gallery = new ArrayList<>();
        gallery.add(primary);
        for (String extra : extras) {
            if (extra != null && !extra.isEmpty() && !gallery.contains(extra)) {
                gallery.add(extra);
            }
        }
        GALLERY_BY_SKU.put(sku, Collections.unmodifiableList(gallery));
    }

    public static final List<String> WOMEN_SUBCATEGORIES = Arrays.asList(
        "All", "Women's Fashion", "Women's Dresses", "T-Shirts", "Jeans & Trousers",
        "Jackets & Hoodies", "Traditional Wear", "Casual Wear", "Luxury Fashion",
        "Dresses", "Sarees", "Kurtis & Kurtas", "Co-ord Sets", "Skirts", "Shirts",
        "Winter Wear", "Jeans", "Jumpsuits", "Activewear"
    );

    public static final List<String> MEN_SUBCATEGORIES = Arrays.asList(
        "All", "Men's Fashion", "Men's Shirts", "T-Shirts", "Jeans & Trousers",
        "Jackets & Hoodies", "Traditional Wear", "Casual Wear", "Luxury Fashion",
        "Blazers", "Suits", "Formal Shirts", "Casual Shirts", "Kurta Sets",
        "Hoodies", "Jackets", "Chinos", "Jeans"
    );

    public static final List<String> FOOTWEAR_SUBCATEGORIES = Arrays.asList(
        "All", "Shoes & Sneakers", "Casual Wear", "Luxury Fashion",
        "Heels", "Sneakers", "Formal Shoes", "Boots", "Sandals", "Sports Shoes"
    );

    public static final List<String> ACCESSORIES_SUBCATEGORIES = Arrays.asList(
        "All", "Handbags", "Watches", "Sunglasses", "Accessories", "Luxury Fashion",
        "Handbags & Totes", "Luxury Watches", "Fine Jewelry", "Silk Scarves",
        "Leather Belts", "Fragrance"
    );

    public enum Silhouette {
        DRESS, SAREE, TOP, BLAZER, TROUSER, SKIRT, HOODIE, KURTA,
        SHOE_HEEL, SHOE_SNEAKER, SHOE_FORMAL, SHOE_BOOT, SHOE_SANDAL,
        HANDBAG, WATCH, SUNGLASSES, JEWELRY, SCARF, BELT, PERFUME
    }

    public static class ProductItem {
        private final String sku;
        private String name;
        private String brand;
        private String gender;               // WOMEN, MEN, UNISEX
        private String department;           // WOMEN, MEN, FOOTWEAR, ACCESSORIES
        private String subcategory;
        private List<String> tags;
        private int price;                   // Stored in INR
        private int originalPrice;           // Stored in INR
        private final double rating;
        private final int reviewCount;
        private int stockQty;
        private String badge;
        private boolean newArrival;
        private boolean trending;
        private boolean bestSeller;
        private boolean active;
        private List<String> sizes;
        private List<String> colors;
        private final Map<String, Integer> sizeStock = new LinkedHashMap<>();
        private final Silhouette silhouette;
        private String description;
        private String specs;
        private String customImagePath;

        public ProductItem(String sku, String name, String department, String subcategory, List<String> tags,
                           int priceInr, int originalPriceInr, double rating, int reviewCount, int stockQty,
                           String badge, boolean newArrival, boolean trending,
                           List<String> sizes, List<String> colors, Silhouette silhouette,
                           String description, String specs) {
            this.sku = sku;
            this.name = name;
            this.brand = "NEXUS LUXE";
            this.department = department;
            this.gender = inferDefaultGender(sku, department);
            this.subcategory = subcategory;
            this.tags = new ArrayList<>(tags);
            this.price = priceInr;
            this.originalPrice = originalPriceInr;
            this.rating = rating;
            this.reviewCount = reviewCount;
            this.stockQty = Math.max(0, stockQty);
            this.badge = badge;
            this.newArrival = newArrival;
            this.trending = trending;
            this.bestSeller = "BESTSELLER".equalsIgnoreCase(badge) || trending;
            this.active = true;
            this.sizes = new ArrayList<>(sizes);
            this.colors = new ArrayList<>(colors);
            this.silhouette = silhouette;
            this.description = description;
            this.specs = specs;
            initializeSizeStockDistribution(this.stockQty);
        }

        private static String inferDefaultGender(String sku, String dept) {
            if ("WOMEN".equalsIgnoreCase(dept)) return "WOMEN";
            if ("MEN".equalsIgnoreCase(dept)) return "MEN";
            if (sku != null && (sku.equals("NXF-301") || sku.equals("NXF-305") || sku.equals("NXF-312") || sku.equals("NXF-313")
                || sku.equals("NXA-401") || sku.equals("NXA-404") || sku.equals("NXA-405") || sku.equals("NXA-408")
                || sku.equals("NXA-410") || sku.equals("NXA-411") || sku.equals("NXA-415") || sku.equals("NXA-416") || sku.equals("NXA-417"))) {
                return "WOMEN";
            }
            if (sku != null && (sku.equals("NXF-303") || sku.equals("NXF-309") || sku.equals("NXF-310")
                || sku.equals("NXA-402") || sku.equals("NXA-406") || sku.equals("NXA-409") || sku.equals("NXA-412") || sku.equals("NXA-413"))) {
                return "MEN";
            }
            return "UNISEX";
        }

        public void initializeSizeStockDistribution(int total) {
            sizeStock.clear();
            if (sizes == null || sizes.isEmpty()) {
                sizeStock.put("Standard", Math.max(0, total));
                this.stockQty = Math.max(0, total);
                return;
            }
            int n = sizes.size();
            int base = Math.max(0, total) / n;
            int rem = Math.max(0, total) % n;
            for (int i = 0; i < n; i++) {
                int qty = base + (i < rem ? 1 : 0);
                sizeStock.put(sizes.get(i), qty);
            }
            recalcTotalStock();
        }

        public void recalcTotalStock() {
            int sum = 0;
            for (int q : sizeStock.values()) {
                sum += Math.max(0, q);
            }
            this.stockQty = sum;
        }

        public String getSku() { return sku; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = (brand == null || brand.trim().isEmpty()) ? "NEXUS LUXE" : brand.trim(); }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender == null ? "UNISEX" : gender.toUpperCase(Locale.ROOT); }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getCategory() { return subcategory != null && !subcategory.isEmpty() ? subcategory : department; }
        public String getSubcategory() { return subcategory; }
        public void setSubcategory(String subcategory) {
            this.subcategory = subcategory;
            if (subcategory != null && !this.tags.contains(subcategory)) {
                this.tags.add(0, subcategory);
            }
        }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = new ArrayList<>(tags); }
        public int getPrice() { return price; }
        public void setPrice(int priceInr) {
            if (priceInr >= 5000) {
                throw new IllegalArgumentException("Product price must be below ₹5,000.");
            }
            this.price = Math.max(1, priceInr);
        }
        public int getOriginalPrice() { return originalPrice; }
        public void setOriginalPrice(int originalPriceInr) {
            if (originalPriceInr >= 5000) {
                throw new IllegalArgumentException("Original product price must be below ₹5,000.");
            }
            this.originalPrice = Math.max(0, originalPriceInr);
        }
        public double getRating() { return rating; }
        public int getReviewCount() { return reviewCount; }
        public int getStockQty() { return stockQty; }
        public void setStockQty(int stockQty) {
            this.stockQty = Math.max(0, stockQty);
            initializeSizeStockDistribution(this.stockQty);
        }
        public Map<String, Integer> getSizeStock() { return Collections.unmodifiableMap(sizeStock); }
        public int getStockForSize(String size) {
            Integer v = sizeStock.get(size);
            return v != null ? v : 0;
        }
        public void setStockForSize(String size, int qty) {
            if (size == null || size.trim().isEmpty()) return;
            sizeStock.put(size, Math.max(0, qty));
            if (!sizes.contains(size)) sizes.add(size);
            recalcTotalStock();
        }
        public void setAllSizeStock(Map<String, Integer> updated) {
            sizeStock.clear();
            sizes.clear();
            for (Map.Entry<String, Integer> e : updated.entrySet()) {
                sizes.add(e.getKey());
                sizeStock.put(e.getKey(), Math.max(0, e.getValue()));
            }
            recalcTotalStock();
        }
        public boolean hasLowStockSize() {
            for (int q : sizeStock.values()) {
                if (q > 0 && q <= 3) return true;
            }
            return false;
        }
        public String getBadge() { return badge; }
        public void setBadge(String badge) { this.badge = badge; }
        public boolean isNewArrival() { return newArrival; }
        public void setNewArrival(boolean newArrival) { this.newArrival = newArrival; }
        public boolean isTrending() { return trending; }
        public void setTrending(boolean trending) { this.trending = trending; }
        public boolean isBestSeller() { return bestSeller; }
        public void setBestSeller(boolean bestSeller) { this.bestSeller = bestSeller; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public List<String> getSizes() { return sizes; }
        public void setSizes(List<String> newSizes) {
            List<String> cleaned = new ArrayList<>();
            for (String s : newSizes) {
                if (s != null && !s.trim().isEmpty()) cleaned.add(s.trim());
            }
            if (cleaned.isEmpty()) cleaned.add("One Size");
            Map<String, Integer> nextMap = new LinkedHashMap<>();
            int oldTotal = Math.max(0, stockQty);
            for (String s : cleaned) {
                nextMap.put(s, sizeStock.containsKey(s) ? sizeStock.get(s) : 0);
            }
            this.sizes = cleaned;
            this.sizeStock.clear();
            this.sizeStock.putAll(nextMap);
            if (sizeStock.values().stream().mapToInt(Integer::intValue).sum() == 0 && oldTotal > 0) {
                initializeSizeStockDistribution(oldTotal);
            } else {
                recalcTotalStock();
            }
        }
        public List<String> getColors() { return colors; }
        public void setColors(List<String> colors) {
            this.colors = new ArrayList<>();
            for (String c : colors) {
                if (c != null && !c.trim().isEmpty()) this.colors.add(c.trim());
            }
            if (this.colors.isEmpty()) this.colors.add("Burgundy");
        }
        public Silhouette getSilhouette() { return silhouette; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getSpecs() { return specs; }
        public void setSpecs(String specs) { this.specs = specs; }
        public String getCustomImagePath() { return customImagePath; }
        public void setCustomImagePath(String customImagePath) { this.customImagePath = customImagePath; }

        public String getImagePath() {
            if (customImagePath != null && !customImagePath.trim().isEmpty()) {
                return customImagePath.trim();
            }
            String mapped = IMAGE_BY_SKU.get(sku);
            if (mapped != null) return mapped;
            if ("MEN".equalsIgnoreCase(department)) return "/images/men/nxm_201_blazer.jpg";
            if ("FOOTWEAR".equalsIgnoreCase(department)) return "/images/footwear/nxf_302_sneakers.jpg";
            if ("ACCESSORIES".equalsIgnoreCase(department)) return "/images/accessories/nxa_401_handbag.jpg";
            return "/images/women/nxw_101_dress.jpg";
        }

        public List<String> getGalleryImages() {
            List<String> result = new ArrayList<>();
            if (customImagePath != null && !customImagePath.trim().isEmpty()) {
                result.add(customImagePath.trim());
            }
            List<String> list = GALLERY_BY_SKU.get(sku);
            if (list != null) {
                for (String g : list) {
                    if (!result.contains(g)) result.add(g);
                }
            }
            if (result.isEmpty()) result.add(getImagePath());
            return Collections.unmodifiableList(result);
        }

        public boolean matchesSubcategory(String sub) {
            if (sub == null || "All".equalsIgnoreCase(sub) || "ALL".equalsIgnoreCase(sub)
                || "All Categories".equalsIgnoreCase(sub) || "All Products".equalsIgnoreCase(sub)) return true;

            String sl = sub.trim().toLowerCase(Locale.ROOT);
            String cur = subcategory == null ? "" : subcategory.trim().toLowerCase(Locale.ROOT);
            String dept = department == null ? "" : department.trim().toLowerCase(Locale.ROOT);
            String gen = gender == null ? "" : gender.trim().toLowerCase(Locale.ROOT);

            if (cur.equals(sl)) return true;
            for (String t : tags) {
                if (t != null && t.trim().equalsIgnoreCase(sub.trim())) return true;
            }

            switch (sl) {
                case "men's fashion":
                    return "men".equals(dept) || "men".equals(gen);
                case "women's fashion":
                    return "women".equals(dept) || "women".equals(gen);
                case "men's shirts":
                    return ("men".equals(dept) || "men".equals(gen)) && cur.contains("shirt");
                case "shirts & t-shirts":
                case "shirts and t-shirts":
                    return cur.contains("shirt") || cur.contains("t-shirt") || cur.contains("polo")
                        || hasTagIgnoreCase("T-Shirts") || hasTagIgnoreCase("Shirts") || hasTagIgnoreCase("Men's Shirts")
                        || hasTagIgnoreCase("Formal Shirts") || hasTagIgnoreCase("Casual Shirts")
                        || hasTagIgnoreCase("Shirts & T-Shirts");
                case "women's dresses":
                    return cur.contains("dress") || cur.contains("gown") || hasTagIgnoreCase("Dresses");
                case "dresses & kurtis":
                case "dresses and kurtis":
                    return cur.contains("dress") || cur.contains("gown") || cur.contains("kurti") || cur.contains("anarkali")
                        || hasTagIgnoreCase("Dresses") || hasTagIgnoreCase("Women's Dresses")
                        || hasTagIgnoreCase("Kurtis & Kurtas") || hasTagIgnoreCase("Kurtis")
                        || hasTagIgnoreCase("Dresses & Kurtis");
                case "t-shirts":
                    return cur.contains("t-shirt") || cur.contains("polo") || hasTagIgnoreCase("T-Shirts") || hasTagIgnoreCase("Tops & T-Shirts");
                case "jeans & trousers":
                case "jeans and trousers":
                    return cur.contains("jean") || cur.contains("trouser") || cur.contains("chino") || cur.contains("pant")
                        || hasTagIgnoreCase("Jeans") || hasTagIgnoreCase("Trousers") || hasTagIgnoreCase("Chinos")
                        || hasTagIgnoreCase("Jeans & Trousers");
                case "jackets & hoodies":
                case "jackets and hoodies":
                    return cur.contains("jacket") || cur.contains("hoodie") || cur.contains("blazer") || cur.contains("coat")
                        || cur.contains("sweater") || cur.contains("cardigan")
                        || hasTagIgnoreCase("Jackets") || hasTagIgnoreCase("Hoodies") || hasTagIgnoreCase("Winter Wear")
                        || hasTagIgnoreCase("Jackets & Hoodies");
                case "shoes & sneakers":
                case "shoes and sneakers":
                    return "footwear".equals(dept) || cur.contains("shoe") || cur.contains("sneaker") || cur.contains("heel")
                        || cur.contains("boot") || cur.contains("sandal") || cur.contains("loafer");
                case "handbags":
                    return cur.contains("handbag") || cur.contains("bag") || cur.contains("tote") || cur.contains("crossbody")
                        || cur.contains("clutch") || cur.contains("satchel") || hasTagIgnoreCase("Handbags");
                case "watches":
                    return cur.contains("watch") || cur.contains("chronograph") || hasTagIgnoreCase("Watches");
                case "sunglasses":
                    return cur.contains("sunglass") || hasTagIgnoreCase("Sunglasses");
                case "accessories":
                case "fashion accessories":
                    return "accessories".equals(dept) || hasTagIgnoreCase("Accessories") || hasTagIgnoreCase("Fashion Accessories");
                case "traditional wear":
                    return cur.contains("saree") || cur.contains("kurti") || cur.contains("kurta") || cur.contains("lehenga")
                        || cur.contains("sherwani") || cur.contains("anarkali") || hasTagIgnoreCase("Ethnic Wear") || hasTagIgnoreCase("Traditional Wear");
                case "casual wear":
                    return cur.contains("casual") || hasTagIgnoreCase("Casual Wear");
                case "luxury fashion":
                    return hasTagIgnoreCase("Luxury Fashion") || "FLAGSHIP".equalsIgnoreCase(badge) || "HERITAGE".equalsIgnoreCase(badge)
                        || "LIMITED".equalsIgnoreCase(badge) || "SIGNATURE".equalsIgnoreCase(badge) || price >= 2000;
                case "tops":
                    return cur.contains("top");
                case "kurtis":
                    return cur.contains("kurti");
                case "shirts":
                    return cur.contains("shirt");
                case "bags":
                    return cur.contains("bag") || cur.contains("tote");
                default:
                    return false;
            }
        }

        private boolean hasTagIgnoreCase(String target) {
            for (String t : tags) {
                if (t != null && t.equalsIgnoreCase(target)) return true;
            }
            return false;
        }

        public boolean hasDiscount() {
            return originalPrice > price && price > 0;
        }

        public int getDiscountPercent() {
            if (!hasDiscount()) return 0;
            return (int) Math.round(((originalPrice - price) * 100.0) / originalPrice);
        }

        public String getStockStatusLabel() {
            if (stockQty <= 0) return "OUT OF STOCK";
            if (stockQty <= 3) return "LOW STOCK";
            return "IN STOCK";
        }
    }

    public static class CartLine {
        private final ProductItem product;
        private final String selectedSize;
        private final String selectedColor;
        private int quantity;

        public CartLine(ProductItem product, String selectedSize, String selectedColor, int quantity) {
            this.product = product;
            this.selectedSize = selectedSize;
            this.selectedColor = selectedColor;
            this.quantity = Math.max(1, quantity);
        }

        public ProductItem getProduct() { return product; }
        public String getSelectedSize() { return selectedSize; }
        public String getSelectedColor() { return selectedColor; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }
        public int getLineTotal() { return product.getPrice() * quantity; }
        public int getLineSavings() {
            if (!product.hasDiscount()) return 0;
            return (product.getOriginalPrice() - product.getPrice()) * quantity;
        }
    }

    public static class OrderLinePreview {
        private final String productName;
        private final String size;
        private final String color;
        private final int quantity;
        private final int lineTotal;

        public OrderLinePreview(String productName, String size, String color, int quantity, int lineTotal) {
            this.productName = productName;
            this.size = size;
            this.color = color;
            this.quantity = quantity;
            this.lineTotal = lineTotal;
        }

        public String getProductName() { return productName; }
        public String getSize() { return size; }
        public String getColor() { return color; }
        public int getQuantity() { return quantity; }
        public int getLineTotal() { return lineTotal; }
    }

    public static class OrderPreview {
        private final String orderNumber;
        private final String customerUsername;
        private final String recipientName;
        private final String streetAddress;
        private final String city;
        private final String postalCode;
        private final String paymentMethod;
        private String status;
        private String paymentStatus;
        private String appliedCouponCode = "";
        private int discountAmount = 0;
        private String createdAt;
        private final int totalAmount;
        private final List<OrderLinePreview> items = new ArrayList<>();

        public OrderPreview(String orderNumber, String customerUsername, String recipientName,
                            String streetAddress, String city, String postalCode,
                            String paymentMethod, String status, int totalAmount) {
            this.orderNumber = orderNumber;
            this.customerUsername = customerUsername;
            this.recipientName = recipientName;
            this.streetAddress = streetAddress;
            this.city = city;
            this.postalCode = postalCode;
            this.paymentMethod = paymentMethod;
            this.status = status;
            this.paymentStatus = "Cash on Delivery".equalsIgnoreCase(paymentMethod) ? "Pending" : "Paid";
            this.totalAmount = totalAmount;
            this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy • HH:mm"));
        }

        public String getOrderNumber() { return orderNumber; }
        public String getCustomerUsername() { return customerUsername; }
        public String getRecipientName() { return recipientName; }
        public String getStreetAddress() { return streetAddress; }
        public String getCity() { return city; }
        public String getPostalCode() { return postalCode; }
        public String getPaymentMethod() { return paymentMethod; }
        public String getStatus() { return status; }
        public void setStatus(String status) { if (status != null && !status.trim().isEmpty()) this.status = status.trim(); }
        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { if (paymentStatus != null && !paymentStatus.trim().isEmpty()) this.paymentStatus = paymentStatus.trim(); }
        public String getAppliedCouponCode() { return appliedCouponCode; }
        public void setAppliedCouponCode(String appliedCouponCode) { this.appliedCouponCode = appliedCouponCode == null ? "" : appliedCouponCode; }
        public int getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(int discountAmount) { this.discountAmount = Math.max(0, discountAmount); }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
        public int getTotalAmount() { return totalAmount; }
        public List<OrderLinePreview> getItems() { return items; }
        public int getTotalQuantity() {
            int q = 0;
            for (OrderLinePreview line : items) q += line.getQuantity();
            return Math.max(1, q);
        }
        public int getSubtotalAmount() {
            int sum = 0;
            for (OrderLinePreview line : items) sum += line.getLineTotal();
            return sum > 0 ? sum : (totalAmount + discountAmount);
        }
        public String getItemsSummary() {
            if (items.isEmpty()) return "Curated Fashion Order";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) sb.append(", ");
                OrderLinePreview l = items.get(i);
                sb.append(l.getQuantity()).append("x ").append(l.getProductName());
            }
            return sb.toString();
        }
    }

    public static class CategoryRecord {
        private final String id;
        private String name;
        private String description;
        private String gender;      // WOMEN, MEN, OTHER
        private String imagePath;
        private boolean active;

        public CategoryRecord(String id, String name, String description, String gender, String imagePath, boolean active) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.gender = gender;
            this.imagePath = imagePath;
            this.active = active;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getImagePath() { return imagePath; }
        public void setImagePath(String imagePath) { this.imagePath = imagePath; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    public static class CustomerRecord {
        private final String customerId;
        private final String username;
        private String fullName;
        private String email;
        private String phone;
        private final String registrationDate;
        private String accountStatus;

        public CustomerRecord(String customerId, String username, String fullName, String email,
                              String phone, String registrationDate, String accountStatus) {
            this.customerId = customerId;
            this.username = username;
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.registrationDate = registrationDate;
            this.accountStatus = accountStatus;
        }

        public String getCustomerId() { return customerId; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getRegistrationDate() { return registrationDate; }
        public String getAccountStatus() { return accountStatus; }
        public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    }

    public static class CouponRecord {
        private final String id;
        private String code;
        private String discountType; // PERCENT or FIXED
        private int discountValue;
        private int minPurchaseAmount;
        private LocalDate expiryDate;
        private boolean active;

        public CouponRecord(String id, String code, String discountType, int discountValue,
                            int minPurchaseAmount, LocalDate expiryDate, boolean active) {
            this.id = id;
            this.code = code.toUpperCase(Locale.ROOT);
            this.discountType = discountType;
            this.discountValue = discountValue;
            this.minPurchaseAmount = minPurchaseAmount;
            this.expiryDate = expiryDate;
            this.active = active;
        }

        public String getId() { return id; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code.toUpperCase(Locale.ROOT); }
        public String getDiscountType() { return discountType; }
        public void setDiscountType(String discountType) { this.discountType = discountType; }
        public int getDiscountValue() { return discountValue; }
        public void setDiscountValue(int discountValue) { this.discountValue = Math.max(1, discountValue); }
        public int getMinPurchaseAmount() { return minPurchaseAmount; }
        public void setMinPurchaseAmount(int minPurchaseAmount) { this.minPurchaseAmount = Math.max(0, minPurchaseAmount); }
        public LocalDate getExpiryDate() { return expiryDate; }
        public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public boolean isExpired() { return expiryDate != null && LocalDate.now().isAfter(expiryDate); }
    }

    public static class CouponValidationResult {
        public final boolean valid;
        public final String message;
        public final int discountAmount;
        public final CouponRecord coupon;

        public CouponValidationResult(boolean valid, String message, int discountAmount, CouponRecord coupon) {
            this.valid = valid;
            this.message = message;
            this.discountAmount = discountAmount;
            this.coupon = coupon;
        }
    }

    public static class StoreSettings {
        private String storeName = "NEXUS LUXE";
        private String tagline = "Discover Your Style. Define Your Identity.";
        private String logoImagePath = "/images/banners/hero_seasonal.jpg";
        private String contactPhone = "+91 22 4890 5500";
        private String contactEmail = "concierge@nexusluxe.in";
        private String storeAddress = "Bandra Kurla Complex, Mumbai, MH 400051";
        private String storeInfo = "Contemporary Women's & Men's Couture, Artisanal Footwear & Luxury Accessories.";
        private String themePreset = "Warm Ivory & Deep Burgundy (Default)";
        private int productsPerRow = 4;
        private boolean showDiscountBadges = true;
        private boolean showLowStockTags = true;

        public String getStoreName() { return storeName; }
        public void setStoreName(String storeName) { this.storeName = storeName; }
        public String getTagline() { return tagline; }
        public void setTagline(String tagline) { this.tagline = tagline; }
        public String getLogoImagePath() { return logoImagePath; }
        public void setLogoImagePath(String logoImagePath) { this.logoImagePath = logoImagePath; }
        public String getContactPhone() { return contactPhone; }
        public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
        public String getContactEmail() { return contactEmail; }
        public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
        public String getStoreAddress() { return storeAddress; }
        public void setStoreAddress(String storeAddress) { this.storeAddress = storeAddress; }
        public String getStoreInfo() { return storeInfo; }
        public void setStoreInfo(String storeInfo) { this.storeInfo = storeInfo; }
        public String getThemePreset() { return themePreset; }
        public void setThemePreset(String themePreset) { this.themePreset = themePreset; }
        public int getProductsPerRow() { return productsPerRow; }
        public void setProductsPerRow(int productsPerRow) { this.productsPerRow = productsPerRow; }
        public boolean isShowDiscountBadges() { return showDiscountBadges; }
        public void setShowDiscountBadges(boolean showDiscountBadges) { this.showDiscountBadges = showDiscountBadges; }
        public boolean isShowLowStockTags() { return showLowStockTags; }
        public void setShowLowStockTags(boolean showLowStockTags) { this.showLowStockTags = showLowStockTags; }
    }

    private final List<ProductItem> catalog = new ArrayList<>();
    private final List<CategoryRecord> categories = new ArrayList<>();
    private final List<CustomerRecord> customerRecords = new ArrayList<>();
    private final List<CouponRecord> coupons = new ArrayList<>();
    private final StoreSettings storeSettings = new StoreSettings();
    private final Map<String, List<CartLine>> mockCarts = new LinkedHashMap<>();
    private final Map<String, Set<String>> mockWishlists = new LinkedHashMap<>();
    private final Map<String, User> mockUsers = new LinkedHashMap<>();
    private final Map<String, String> mockPasswords = new LinkedHashMap<>();
    private final List<OrderPreview> sampleOrders = new ArrayList<>();
    private final Set<String> newsletterEmails = new LinkedHashSet<>();
    private final AtomicInteger orderSeq = new AtomicInteger(9482);
    private final AtomicInteger mockUserSeq = new AtomicInteger(102);
    private final AtomicInteger catSeq = new AtomicInteger(40);
    private final AtomicInteger couponSeq = new AtomicInteger(104);

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderService orderService = new OrderService();

    private UiMockStore() {
        seedAccounts();
        seedCategories();
        seedFashionCatalog();
        seedOrders();
        seedCoupons();
        syncWithDatabaseInitial();
    }

    public static UiMockStore getInstance() {
        return INSTANCE;
    }

    public boolean isDatabaseAvailable() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void syncWithDatabaseInitial() {
        if (!isDatabaseAvailable()) return;
        try {
            productDAO.ensureSchemaReady();
            // Seed missing seed products into MySQL without overwriting existing DB products
            List<Product> seedEntities = new ArrayList<>();
            for (ProductItem item : catalog) {
                seedEntities.add(toEntity(item));
            }
            productDAO.seedMissingProducts(seedEntities);
            categoryDAO.seedMissingCategories(categories);
            syncCatalogFromDatabase();
            syncOrdersFromDatabase();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Reloads catalog from MySQL when database is online so Admin edits and additions
     * immediately reflect across Customer Shopping Pages.
     */
    public synchronized void syncCatalogFromDatabase() {
        if (!isDatabaseAvailable()) return;
        try {
            List<Product> dbProducts = productDAO.findAll();
            if (dbProducts.isEmpty()) return;

            Map<String, ProductItem> existingBySku = new HashMap<>();
            for (ProductItem it : catalog) {
                existingBySku.put(it.getSku().toUpperCase(Locale.ROOT), it);
            }

            List<ProductItem> merged = new ArrayList<>();
            for (Product dp : dbProducts) {
                ProductItem seedMatch = existingBySku.get(dp.getSku().toUpperCase(Locale.ROOT));
                ProductItem uiItem = fromEntity(dp, seedMatch);
                merged.add(uiItem);
            }
            catalog.clear();
            catalog.addAll(merged);

            List<CategoryRecord> dbCats = categoryDAO.findAll();
            if (!dbCats.isEmpty()) {
                categories.clear();
                categories.addAll(dbCats);
            }
        } catch (Throwable ignored) {
        }
    }

    private void syncOrdersFromDatabase() {
        if (!isDatabaseAvailable()) return;
        try {
            List<Order> dbOrders = orderDAO.findAllOrders();
            if (dbOrders.isEmpty()) return;
            Set<String> seen = new LinkedHashSet<>();
            List<OrderPreview> combined = new ArrayList<>();
            for (Order o : dbOrders) {
                OrderPreview p = new OrderPreview(
                    o.getOrderNumber(), o.getCustomerUsername(), o.getRecipientName(),
                    o.getStreetAddress(), o.getCity(), o.getPostalCode(),
                    o.getPaymentMethod(), o.getStatus(), o.getTotalAmount()
                );
                p.setPaymentStatus(o.getPaymentStatus());
                p.setDiscountAmount(o.getDiscountAmount());
                p.setAppliedCouponCode(o.getCouponCode());
                if (o.getCreatedAt() != null) {
                    p.setCreatedAt(o.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy • HH:mm")));
                }
                for (OrderItem li : o.getItems()) {
                    p.getItems().add(new OrderLinePreview(
                        li.getProductName(), li.getSize(), li.getColor(), li.getQuantity(), li.getLineTotal()));
                }
                combined.add(p);
                seen.add(o.getOrderNumber());
            }
            for (OrderPreview seed : sampleOrders) {
                if (!seen.contains(seed.getOrderNumber())) {
                    combined.add(seed);
                }
            }
            sampleOrders.clear();
            sampleOrders.addAll(combined);
        } catch (Throwable ignored) {
        }
    }

    private Product toEntity(ProductItem item) {
        Product p = new Product(
            item.getSku(), item.getName(), item.getDescription(),
            item.getSubcategory(), item.getDepartment(),
            item.getPrice(), item.getOriginalPrice(), item.getStockQty()
        );
        p.setBrand(item.getBrand());
        p.setSubcategory(item.getSubcategory());
        p.setGender(item.getGender());
        p.setTags(String.join(", ", item.getTags()));
        p.setCurrency("INR");
        p.setBadge(item.getBadge());
        p.setNewArrival(item.isNewArrival());
        p.setTrending(item.isTrending());
        p.setBestSeller(item.isBestSeller());
        p.setSizes(String.join(", ", item.getSizes()));
        p.setColors(String.join(", ", item.getColors()));
        p.setSpecs(item.getSpecs());
        p.setImagePath(item.getImagePath());
        p.setGalleryImages(String.join("|", item.getGalleryImages()));
        p.setRating(item.getRating());
        p.setReviewCount(item.getReviewCount());
        p.setActive(item.isActive());
        p.setSizeStock(item.getSizeStock());
        return p;
    }

    private ProductItem fromEntity(Product dp, ProductItem seedMatch) {
        List<String> tags = splitCsvList(dp.getTags());
        if (tags.isEmpty() && seedMatch != null) tags = new ArrayList<>(seedMatch.getTags());
        if (tags.isEmpty() && dp.getSubcategory() != null) tags.add(dp.getSubcategory());

        List<String> sizes = splitCsvList(dp.getSizes());
        if (sizes.isEmpty()) sizes = seedMatch != null ? new ArrayList<>(seedMatch.getSizes()) : Arrays.asList("S", "M", "L", "XL");

        List<String> colors = splitCsvList(dp.getColors());
        if (colors.isEmpty()) colors = seedMatch != null ? new ArrayList<>(seedMatch.getColors()) : Arrays.asList("Burgundy", "Ivory");

        Silhouette sil = seedMatch != null ? seedMatch.getSilhouette() : inferSilhouette(dp.getDepartment(), dp.getSubcategory());
        String specs = (dp.getSpecs() != null && !dp.getSpecs().isEmpty()) ? dp.getSpecs()
            : (seedMatch != null ? seedMatch.getSpecs() : "Brand: " + dp.getBrand() + " | SKU: " + dp.getSku());

        ProductItem item = new ProductItem(
            dp.getSku(), dp.getName(), dp.getDepartment(), dp.getSubcategory(), tags,
            dp.getPrice(), dp.getOriginalPrice(), dp.getRating(), dp.getReviewCount(),
            dp.getStockQty(), dp.getBadge(), dp.isNewArrival(), dp.isTrending(),
            sizes, colors, sil, dp.getDescription(), specs
        );
        item.setBrand(dp.getBrand());
        item.setGender(dp.getGender());
        item.setBestSeller(dp.isBestSeller());
        item.setActive(dp.isActive());
        if (!dp.getSizeStock().isEmpty()) {
            item.setAllSizeStock(dp.getSizeStock());
        }
        if (dp.getImagePath() != null && !dp.getImagePath().trim().isEmpty()) {
            item.setCustomImagePath(dp.getImagePath().trim());
        }
        return item;
    }

    private static List<String> splitCsvList(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        for (String part : raw.split(",")) {
            String t = part.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    private static Silhouette inferSilhouette(String dept, String subcat) {
        String s = subcat == null ? "" : subcat.toLowerCase(Locale.ROOT);
        if (s.contains("watch")) return Silhouette.WATCH;
        if (s.contains("sunglass")) return Silhouette.SUNGLASSES;
        if (s.contains("bag") || s.contains("tote")) return Silhouette.HANDBAG;
        if (s.contains("heel")) return Silhouette.SHOE_HEEL;
        if (s.contains("sneaker") || s.contains("shoe")) return Silhouette.SHOE_SNEAKER;
        if (s.contains("boot")) return Silhouette.SHOE_BOOT;
        if (s.contains("sandal")) return Silhouette.SHOE_SANDAL;
        if (s.contains("saree")) return Silhouette.SAREE;
        if (s.contains("kurta") || s.contains("kurti") || s.contains("traditional")) return Silhouette.KURTA;
        if (s.contains("jean") || s.contains("trouser") || s.contains("chino")) return Silhouette.TROUSER;
        if (s.contains("hoodie")) return Silhouette.HOODIE;
        if ("MEN".equalsIgnoreCase(dept)) return Silhouette.BLAZER;
        if ("FOOTWEAR".equalsIgnoreCase(dept)) return Silhouette.SHOE_SNEAKER;
        if ("ACCESSORIES".equalsIgnoreCase(dept)) return Silhouette.HANDBAG;
        return Silhouette.DRESS;
    }

    private void seedAccounts() {
        User cust = new User("alex_customer", "", "CUSTOMER");
        cust.setUserId(101);
        mockUsers.put("alex_customer", cust);
        mockPasswords.put("alex_customer", "CustomerPass@123");

        User adm = new User("nexus_admin", "", "ADMIN");
        adm.setUserId(1);
        mockUsers.put("nexus_admin", adm);
        mockPasswords.put("nexus_admin", "AdminMaster@2026");

        customerRecords.add(new CustomerRecord("CUS-1001", "alex_customer", "Alex Mercer", "alex.mercer@nexusluxe.in", "+91 98201 11048", "Oct 12, 2026", "VIP"));
        customerRecords.add(new CustomerRecord("CUS-1002", "varshith", "Varshith Rao", "varshith.rao@example.in", "+91 98450 22192", "Oct 24, 2026", "Active"));
        customerRecords.add(new CustomerRecord("CUS-1003", "sophia_laurent", "Sophia Laurent", "sophia.laurent@atelier.fr", "+91 98111 33174", "Nov 02, 2026", "VIP"));
        customerRecords.add(new CustomerRecord("CUS-1004", "aarav_mehta", "Aarav Mehta", "aarav.mehta@example.in", "+91 98201 44120", "Nov 09, 2026", "Active"));
        customerRecords.add(new CustomerRecord("CUS-1005", "elena_rostova", "Elena Rostova", "elena.r@example.com", "+91 98330 55133", "Nov 18, 2026", "Active"));
        customerRecords.add(new CustomerRecord("CUS-1006", "marcus_vance", "Marcus Vance", "m.vance@example.com", "+91 98710 66187", "Nov 25, 2026", "Suspended"));
    }

    private void seedCategories() {
        // Core 15 Storefront Categories
        categories.add(new CategoryRecord("CAT-01", "Men's Fashion", "Tailored suits, blazers, shirts & modern menswear staples.", "MEN", "/images/men/nxm_201_blazer.jpg", true));
        categories.add(new CategoryRecord("CAT-02", "Women's Fashion", "Mulberry silk dresses, sarees, co-ords & contemporary womenswear.", "WOMEN", "/images/women/nxw_101_dress.jpg", true));
        categories.add(new CategoryRecord("CAT-03", "Men's Shirts", "Egyptian cotton formal dress shirts & Normandy linen casual shirts.", "MEN", "/images/men/nxm_203_formal_shirt.jpg", true));
        categories.add(new CategoryRecord("CAT-04", "Women's Dresses", "Silk midi dresses, velvet evening gowns & champagne slip silhouettes.", "WOMEN", "/images/women/nxw_112_champagne_dress.jpg", true));
        categories.add(new CategoryRecord("CAT-05", "T-Shirts", "Combed organic cotton tees, knitted polos & oversized studio tees.", "OTHER", "/images/men/nxm_211_polo_tshirt.jpg", true));
        categories.add(new CategoryRecord("CAT-06", "Jeans & Trousers", "Japanese selvedge denim, tailored wool trousers & sculpted chinos.", "OTHER", "/images/men/nxm_209_jeans.jpg", true));
        categories.add(new CategoryRecord("CAT-07", "Jackets & Hoodies", "Lambskin leather biker jackets, suede bombers & heavyweight hoodies.", "OTHER", "/images/men/nxm_215_leather_jacket.jpg", true));
        categories.add(new CategoryRecord("CAT-08", "Shoes & Sneakers", "Calfskin sneakers, suede heels, Goodyear Oxfords, loafers & boots.", "OTHER", "/images/footwear/nxf_302_sneakers.jpg", true));
        categories.add(new CategoryRecord("CAT-09", "Handbags", "Italian pebbled leather totes, quilted crossbody & evening bags.", "OTHER", "/images/accessories/nxa_408_crossbody.jpg", true));
        categories.add(new CategoryRecord("CAT-10", "Watches", "Swiss quartz moonphase & stainless steel chronograph timepieces.", "OTHER", "/images/accessories/nxa_409_chronograph.jpg", true));
        categories.add(new CategoryRecord("CAT-11", "Sunglasses", "Hand-carved Mazzucchelli acetate & polarized aviator sunglasses.", "OTHER", "/images/accessories/nxa_403_sunglasses.jpg", true));
        categories.add(new CategoryRecord("CAT-12", "Accessories", "Fine pearl jewelry, mulberry silk scarves, leather belts & wallets.", "OTHER", "/images/accessories/nxa_404_jewelry.jpg", true));
        categories.add(new CategoryRecord("CAT-13", "Traditional Wear", "Handwoven Banarasi sarees, Chanderi kurtis, Anarkalis & kurta sets.", "OTHER", "/images/women/nxw_102_saree.jpg", true));
        categories.add(new CategoryRecord("CAT-14", "Casual Wear", "Effortless linen shirts, pleated skirts, chinos & everyday essentials.", "OTHER", "/images/men/nxm_204_casual_shirt.jpg", true));
        categories.add(new CategoryRecord("CAT-15", "Luxury Fashion", "Flagship couture coats, three-piece suits, fragrances & collector pieces.", "OTHER", "/images/women/nxw_107_coat.jpg", true));
        categories.add(new CategoryRecord("CAT-16", "Shirts & T-Shirts", "Crisp Oxford shirts, Normandy linen shirts & Supima cotton tees.", "OTHER", "/images/men/nxm_210_tshirt.jpg", true));
        categories.add(new CategoryRecord("CAT-17", "Dresses & Kurtis", "Silk evening dresses, wrap silhouettes & Chanderi embroidered kurtis.", "WOMEN", "/images/women/nxw_118_festive_kurta.jpg", true));
        categories.add(new CategoryRecord("CAT-18", "Fashion Accessories", "Curated fine jewelry, silk scarves, cashmere shawls & leather goods.", "OTHER", "/images/accessories/nxa_405_scarf.jpg", true));
    }

    private void seedCoupons() {
        // Indian Rupee promotional coupons tailored for < ₹5,000 fashion catalog
        coupons.add(new CouponRecord("CPN-101", "LUXE20", "PERCENT", 20, 1500, LocalDate.of(2027, 6, 30), true));
        coupons.add(new CouponRecord("CPN-102", "ATELIER50", "FIXED", 250, 1200, LocalDate.of(2027, 3, 31), true));
        coupons.add(new CouponRecord("CPN-103", "WELCOME15", "PERCENT", 15, 999, LocalDate.of(2027, 12, 31), true));
        coupons.add(new CouponRecord("CPN-104", "SEASONAL100", "FIXED", 500, 2499, LocalDate.of(2026, 10, 15), false));
    }

    private void seedFashionCatalog() {
        List<String> stdSizes = Arrays.asList("XS", "S", "M", "L", "XL");
        List<String> shoeSizes = Arrays.asList("UK 5", "UK 6", "UK 7", "UK 8", "UK 9", "UK 10");
        List<String> oneSize = Arrays.asList("One Size");

        // =====================================================================
        // PART A: EXISTING 33 PRODUCTS (PRESERVED & CONVERTED ONCE TO INR)
        // =====================================================================

        // --- WOMEN'S FASHION (Existing 10) ---
        addInr("NXW-101", "Étoile Silk Burgundy Midi Dress", "WOMEN", "Women's Dresses",
            Arrays.asList("Women's Fashion", "Women's Dresses", "Luxury Fashion", "Dresses"),
            1999, 2499, 4.9, 184, 14, "TRENDING", true, true,
            stdSizes, Arrays.asList("Burgundy", "Dusty Rose", "Ivory"), Silhouette.DRESS,
            "Bias-cut 100% mulberry silk midi dress with draped cowl neckline and fluid evening silhouette.",
            "Fabric: 100% Mulberry Silk | Fit: Tailored Bias Cut | Care: Dry Clean Only | Collection: Autumn Atelier");

        addInr("NXW-102", "Kaveri Zari Banarasi Silk Saree", "WOMEN", "Traditional Wear",
            Arrays.asList("Women's Fashion", "Traditional Wear", "Luxury Fashion", "Sarees", "Ethnic Wear"),
            3499, 4399, 5.0, 129, 7, "HERITAGE", false, true,
            oneSize, Arrays.asList("Burgundy", "Champagne Gold", "Emerald"), Silhouette.SAREE,
            "Handwoven Katan silk Banarasi saree finished with antique gold zari border and matching unstitched blouse.",
            "Weave: Handloom Banarasi Katan Silk | Length: 5.5m + 0.8m Blouse | Finish: Antique Zari");

        addInr("NXW-103", "Rosewood Chanderi Embroidered Kurti", "WOMEN", "Traditional Wear",
            Arrays.asList("Women's Fashion", "Traditional Wear", "Casual Wear", "Kurtis & Kurtas"),
            999, 1299, 4.8, 96, 18, "NEW ARRIVAL", true, false,
            stdSizes, Arrays.asList("Dusty Rose", "Ivory", "Sage"), Silhouette.KURTA,
            "Lightweight Chanderi silk-cotton straight kurta featuring tonal resham floral embroidery.",
            "Fabric: Chanderi Silk Cotton | Lining: Soft Mulmul | Length: Knee-Length | Occasion: Festive & Daywear");

        addInr("NXW-104", "Milano Double-Breasted Linen Co-ord Set", "WOMEN", "Women's Fashion",
            Arrays.asList("Women's Fashion", "Casual Wear", "Co-ord Sets"),
            2199, 2799, 4.8, 74, 11, "BESTSELLER", true, true,
            stdSizes, Arrays.asList("Ivory", "Camel", "Charcoal"), Silhouette.BLAZER,
            "Structured tailored vest and high-waisted wide-leg trouser co-ord crafted in breathable European linen.",
            "Fabric: 100% Belgian Linen | Closure: Horn Buttons | Fit: Relaxed Tailored");

        addInr("NXW-105", "Atelier Satin Pleated Midi Skirt", "WOMEN", "Women's Fashion",
            Arrays.asList("Women's Fashion", "Casual Wear", "Skirts"),
            1099, 0, 4.7, 63, 20, "NEW ARRIVAL", true, false,
            stdSizes, Arrays.asList("Dusty Rose", "Champagne", "Charcoal"), Silhouette.SKIRT,
            "Knife-pleated fluid satin midi skirt with concealed elastic waistband for effortless movement.",
            "Fabric: Eco-Viscose Satin | Waist: High-Rise | Length: 33 inches");

        addInr("NXW-106", "Riviera Poplin Crisp Button Shirt", "WOMEN", "Women's Fashion",
            Arrays.asList("Women's Fashion", "Casual Wear", "Shirts"),
            899, 1149, 4.7, 112, 24, "CLASSIC", false, false,
            stdSizes, Arrays.asList("Ivory", "Dusty Rose", "Navy"), Silhouette.TOP,
            "Relaxed-fit organic Supima cotton poplin shirt with mother-of-pearl buttons and French cuffs.",
            "Fabric: 100% Supima Cotton | Collar: Pointed Tailored | Care: Machine Wash Cold");

        addInr("NXW-107", "Sienna Cashmere Wrap Trench Coat", "WOMEN", "Jackets & Hoodies",
            Arrays.asList("Women's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Winter Wear"),
            3299, 4199, 4.9, 88, 3, "LIMITED", false, true,
            stdSizes, Arrays.asList("Camel", "Burgundy", "Charcoal"), Silhouette.BLAZER,
            "Double-faced wool-cashmere belted coat with notched lapels and deep welt pockets.",
            "Blend: 85% Virgin Wool, 15% Cashmere | Weight: Mid-Heavy Winter | Fit: Belted");

        addInr("NXW-108", "Verona High-Rise Sculpt Denim Jeans", "WOMEN", "Jeans & Trousers",
            Arrays.asList("Women's Fashion", "Jeans & Trousers", "Casual Wear", "Jeans"),
            1299, 1649, 4.8, 151, 19, "ESSENTIAL", false, true,
            stdSizes, Arrays.asList("Indigo", "Charcoal", "Ivory"), Silhouette.TROUSER,
            "Vintage-wash organic Turkish denim with sculpted high-rise waist and straight ankle silhouette.",
            "Fabric: 98% Organic Cotton, 2% Elastane | Rise: High (11 in) | Inseam: 29 in");

        addInr("NXW-109", "Aria Belted Crepe Tailored Jumpsuit", "WOMEN", "Women's Dresses",
            Arrays.asList("Women's Fashion", "Women's Dresses", "Luxury Fashion", "Jumpsuits"),
            1899, 2399, 4.8, 54, 9, "NEW ARRIVAL", true, false,
            stdSizes, Arrays.asList("Charcoal", "Burgundy", "Ivory"), Silhouette.DRESS,
            "Sleeveless wide-leg crepe jumpsuit cinched with a gold-tipped self-tie waist belt.",
            "Fabric: Matte Japanese Crepe | Lining: Full | Closure: Concealed Back Zip");

        addInr("NXW-110", "Aura Seamless Sculpt Activewear Set", "WOMEN", "T-Shirts",
            Arrays.asList("Women's Fashion", "T-Shirts", "Casual Wear", "Activewear"),
            749, 949, 4.7, 92, 22, "STUDIO", true, false,
            stdSizes, Arrays.asList("Dusty Rose", "Burgundy", "Sage"), Silhouette.TOP,
            "Four-way stretch breathable studio ribbed tank and high-support legging set.",
            "Fabric: Recycled Polyamide Knit | Support: Medium-High | Moisture Wicking");

        // --- MEN'S FASHION (Existing 10) ---
        addInr("NXM-201", "Savile Burgundy Wool Tailored Blazer", "MEN", "Men's Fashion",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Blazers"),
            2999, 3799, 4.9, 108, 6, "TRENDING", true, true,
            stdSizes, Arrays.asList("Burgundy", "Charcoal", "Navy"), Silhouette.BLAZER,
            "Half-canvas Italian merino wool blazer with structured shoulders and Bemberg cupro lining.",
            "Fabric: 100% Super 120s Italian Wool | Fit: Modern Tailored | Pockets: Flap & Ticket");

        addInr("NXM-202", "Monaco Three-Piece Charcoal Wool Suit", "MEN", "Men's Fashion",
            Arrays.asList("Men's Fashion", "Luxury Fashion", "Suits"),
            4499, 4949, 5.0, 67, 4, "FLAGSHIP", false, true,
            stdSizes, Arrays.asList("Charcoal", "Navy", "Burgundy"), Silhouette.BLAZER,
            "Full three-piece sartorial suit pairing a two-button jacket, waistcoat, and flat-front trousers.",
            "Fabric: Super 130s Worsted Wool | Construction: Floating Chest Canvas | Drop: 6");

        addInr("NXM-203", "Oxford Supima Crisp Formal Shirt", "MEN", "Men's Shirts",
            Arrays.asList("Men's Fashion", "Men's Shirts", "Formal Shirts"),
            999, 1299, 4.8, 175, 28, "ESSENTIAL", false, false,
            stdSizes, Arrays.asList("Ivory", "Dusty Rose", "Navy"), Silhouette.TOP,
            "Wrinkle-resistant two-ply Egyptian cotton dress shirt with cutaway collar and mitered cuffs.",
            "Fabric: 100% 2-Ply Egyptian Cotton | Weave: Fine Twill | Fit: Tailored");

        addInr("NXM-204", "Riviera Relaxed Linen Casual Shirt", "MEN", "Men's Shirts",
            Arrays.asList("Men's Fashion", "Men's Shirts", "Casual Wear", "Casual Shirts"),
            1099, 1399, 4.7, 134, 21, "NEW ARRIVAL", true, true,
            stdSizes, Arrays.asList("Ivory", "Camel", "Sage"), Silhouette.TOP,
            "Garment-washed Normandy linen shirt with camp collar and breathable summer drape.",
            "Fabric: 100% Normandy Linen | Wash: Enzyme Softened | Fit: Relaxed");

        addInr("NXM-205", "Nawab Ivory Silk-Blend Kurta Set", "MEN", "Traditional Wear",
            Arrays.asList("Men's Fashion", "Traditional Wear", "Luxury Fashion", "Kurta Sets"),
            1799, 2299, 4.9, 83, 9, "FESTIVE", true, true,
            stdSizes, Arrays.asList("Ivory", "Burgundy", "Gold"), Silhouette.KURTA,
            "Mandarin-collar raw silk-blend kurta paired with tailored churidar trousers and pocket square.",
            "Fabric: Mulberry Silk & Cotton | Embroidery: Thread Placket | Set: 2-Piece");

        addInr("NXM-206", "Noir Heavyweight Oversized Hoodie", "MEN", "Jackets & Hoodies",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Casual Wear", "Hoodies"),
            1199, 1499, 4.8, 198, 16, "TRENDING", true, true,
            stdSizes, Arrays.asList("Charcoal", "Burgundy", "Ivory"), Silhouette.HOODIE,
            "480gsm organic French terry drop-shoulder hoodie with double-lined hood and tonal emblem.",
            "Weight: 480gsm Loopback Cotton | Fit: Boxy Oversized | Rib: 2x2 Heavy Cuff");

        addInr("NXM-207", "Atelier Heritage Suede Bomber Jacket", "MEN", "Jackets & Hoodies",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Jackets"),
            2999, 3799, 4.9, 61, 2, "LOW STOCK", false, true,
            stdSizes, Arrays.asList("Camel", "Chocolate", "Charcoal"), Silhouette.BLAZER,
            "Supple calfskin suede blouson jacket with brushed brass two-way zipper and quilted lining.",
            "Material: 100% Calf Suede | Lining: Satin Quilted | Care: Leather Specialist");

        addInr("NXM-208", "Mayfair Stretch Tapered Chinos", "MEN", "Jeans & Trousers",
            Arrays.asList("Men's Fashion", "Jeans & Trousers", "Casual Wear", "Chinos"),
            1199, 1499, 4.7, 143, 30, "CLASSIC", false, false,
            stdSizes, Arrays.asList("Camel", "Navy", "Charcoal"), Silhouette.TROUSER,
            "Peached cotton-twill tapered chinos engineered with subtle comfort stretch.",
            "Fabric: 97% Cotton Twill, 3% Elastane | Fit: Slim Tapered");

        addInr("NXM-209", "Selvedge Raw Indigo Tapered Jeans", "MEN", "Jeans & Trousers",
            Arrays.asList("Men's Fashion", "Jeans & Trousers", "Casual Wear", "Jeans"),
            1699, 0, 4.8, 89, 17, "DENIM", false, false,
            stdSizes, Arrays.asList("Indigo", "Charcoal"), Silhouette.TROUSER,
            "13.5oz Japanese red-line selvedge denim crafted for structured wear and natural fade.",
            "Weight: 13.5oz Japanese Selvedge | Hardware: Brushed Copper Rivets");

        addInr("NXM-210", "Apex Merino Crewneck Tee", "MEN", "T-Shirts",
            Arrays.asList("Men's Fashion", "T-Shirts", "Casual Wear"),
            549, 699, 4.7, 164, 26, "NEW ARRIVAL", true, false,
            stdSizes, Arrays.asList("Ivory", "Burgundy", "Charcoal"), Silhouette.TOP,
            "Ultra-fine combed organic cotton heavyweight tee with structured mock-rib neckline.",
            "Fabric: 280gsm Combed Jersey | Fit: Modern Relaxed | Pre-Shrunk");

        // --- FOOTWEAR (Existing 6) ---
        addInr("NXF-301", "Rosé Suede Pointed Block Heels", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Women's Fashion", "Shoes & Sneakers", "Heels"),
            1799, 2299, 4.9, 91, 10, "TRENDING", true, true,
            shoeSizes, Arrays.asList("Dusty Rose", "Burgundy", "Ivory"), Silhouette.SHOE_HEEL,
            "Italian kid-suede pointed pumps set on an architectural 75mm sculptural block heel.",
            "Upper: Italian Kid Suede | Sole: Buffed Leather | Heel Height: 75mm");

        addInr("NXF-302", "Veloce Minimalist Calfskin Sneakers", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Casual Wear", "Sneakers"),
            1699, 2149, 4.8, 214, 15, "BESTSELLER", true, true,
            shoeSizes, Arrays.asList("Ivory", "Charcoal", "Burgundy"), Silhouette.SHOE_SNEAKER,
            "Hand-stitched Nappa leather court sneakers with tonal Margom cupsole and cushioned footbed.",
            "Upper: Full-Grain Nappa Leather | Outsole: Stitched Rubber | Origin: Portugal");

        addInr("NXF-303", "Windsor Wholecut Oxford Formal Shoes", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Men's Fashion", "Shoes & Sneakers", "Luxury Fashion", "Formal Shoes"),
            2999, 3799, 4.9, 77, 8, "ATELIER", false, false,
            shoeSizes, Arrays.asList("Chocolate", "Charcoal", "Burgundy"), Silhouette.SHOE_FORMAL,
            "Goodyear-welted wholecut box-calf Oxford shoes hand-burnished for evening tailoring.",
            "Construction: Goodyear Welt | Upper: French Box Calf | Sole: Oak-Bark Leather");

        addInr("NXF-304", "Chelsea Espresso Leather Ankle Boots", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Boots", "Luxury Fashion"),
            2699, 3399, 4.8, 105, 5, "NEW ARRIVAL", true, true,
            shoeSizes, Arrays.asList("Chocolate", "Charcoal", "Camel"), Silhouette.SHOE_BOOT,
            "Pull-on Chelsea boots with weatherproof storm welt, elastic gussets, and stacked heel.",
            "Upper: Waxed Pull-Up Calfskin | Sole: Commando Rubber Grip");

        addInr("NXF-305", "Capri Braided Leather Strappy Sandals", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Women's Fashion", "Shoes & Sneakers", "Casual Wear", "Sandals"),
            999, 1299, 4.7, 68, 19, "RESORT", true, false,
            shoeSizes, Arrays.asList("Camel", "Ivory", "Gold"), Silhouette.SHOE_SANDAL,
            "Artisanal braided leather flat sandals with padded memory-foam insole.",
            "Upper: Vegetable-Tanned Leather | Heel: 15mm Stacked Flat");

        addInr("NXF-306", "Kinetic Knit Aero Sports Runners", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Casual Wear", "Sports Shoes"),
            1499, 1899, 4.8, 142, 21, "PERFORMANCE", false, true,
            shoeSizes, Arrays.asList("Ivory", "Charcoal", "Dusty Rose"), Silhouette.SHOE_SNEAKER,
            "Engineered breathable knit runner with dual-density EVA energy-return midsole.",
            "Upper: Seamless Technical Knit | Cushioning: Dual-Density EVA");

        // --- ACCESSORIES (Existing 7) ---
        addInr("NXA-401", "Marquise Burgundy Structured Tote Bag", "ACCESSORIES", "Handbags",
            Arrays.asList("Women's Fashion", "Handbags", "Accessories", "Luxury Fashion"),
            2299, 2899, 4.9, 136, 7, "TRENDING", true, true,
            oneSize, Arrays.asList("Burgundy", "Camel", "Charcoal"), Silhouette.HANDBAG,
            "Full-grain pebbled calfskin tote featuring brushed gold lock clasp and suede-lined interior.",
            "Dimensions: 34 x 26 x 13 cm | Strap: Detachable Crossbody | Hardware: Brushed Brass");

        addInr("NXA-402", "Aura Champagne Dress Watch 38mm", "ACCESSORIES", "Watches",
            Arrays.asList("Men's Fashion", "Watches", "Accessories", "Luxury Fashion"),
            2799, 3499, 5.0, 94, 4, "FLAGSHIP", false, true,
            oneSize, Arrays.asList("Champagne Gold", "Burgundy", "Charcoal"), Silhouette.WATCH,
            "Slim sapphire-crystal dress timepiece with sunray ivory dial and Italian alligator-embossed strap.",
            "Movement: Swiss Quartz | Case: 38mm Stainless Gold PVD | Crystal: Sapphire");

        addInr("NXA-403", "Solstice Tortoiseshell Acetate Sunglasses", "ACCESSORIES", "Sunglasses",
            Arrays.asList("Sunglasses", "Accessories", "Casual Wear"),
            799, 999, 4.8, 82, 16, "NEW ARRIVAL", true, false,
            oneSize, Arrays.asList("Chocolate", "Charcoal", "Burgundy"), Silhouette.SUNGLASSES,
            "Hand-carved Mazzucchelli cellulose acetate frames fitted with polarized UV400 bronze lenses.",
            "Frame: Italian Acetate | Lenses: Polarized CR-39 UV400 | Case: Hard Linen Included");

        addInr("NXA-404", "Lumière Pearl & Rose-Gold Drop Necklace", "ACCESSORIES", "Accessories",
            Arrays.asList("Women's Fashion", "Accessories", "Luxury Fashion", "Fine Jewelry"),
            749, 949, 4.9, 71, 9, "GIFT EDIT", true, true,
            oneSize, Arrays.asList("Champagne Gold", "Ivory", "Dusty Rose"), Silhouette.JEWELRY,
            "Freshwater baroque pearl pendant suspended on an 18k rose-gold vermeil box chain.",
            "Metal: 18k Rose-Gold Vermeil over Sterling Silver | Stone: Natural Baroque Pearl");

        addInr("NXA-405", "Como Printed Mulberry Silk Scarf", "ACCESSORIES", "Accessories",
            Arrays.asList("Women's Fashion", "Accessories", "Luxury Fashion", "Silk Scarves"),
            549, 0, 4.8, 65, 22, "ATELIER", false, false,
            oneSize, Arrays.asList("Dusty Rose", "Burgundy", "Ivory"), Silhouette.SCARF,
            "90cm square hand-rolled mulberry silk twill scarf showcasing botanical archival motifs.",
            "Material: 100% 16-Momme Mulberry Silk | Edges: Hand-Rolled");

        addInr("NXA-406", "Saddle Reversible Leather Dress Belt", "ACCESSORIES", "Accessories",
            Arrays.asList("Men's Fashion", "Accessories", "Leather Belts"),
            599, 799, 4.7, 118, 25, "ESSENTIAL", false, false,
            Arrays.asList("S (30)", "M (32)", "L (34)", "XL (36)"),
            Arrays.asList("Chocolate", "Charcoal", "Burgundy"), Silhouette.BELT,
            "Reversible full-grain smooth calfskin belt with swivel brushed-gold buckle.",
            "Width: 32mm | Material: Reversible Full-Grain Calfskin");

        addInr("NXA-407", "Velours Rose & Oud Eau de Parfum", "ACCESSORIES", "Accessories",
            Arrays.asList("Accessories", "Luxury Fashion", "Fragrance"),
            899, 1149, 4.9, 103, 12, "SIGNATURE", true, true,
            Arrays.asList("50 ml", "100 ml"),
            Arrays.asList("Burgundy", "Champagne Gold"), Silhouette.PERFUME,
            "Warm amber-floral extrait blending Damask rose, saffron, velvet oud, and smoked sandalwood.",
            "Concentration: Eau de Parfum 22% | Top: Saffron | Heart: Damask Rose | Base: Oud");

        // =====================================================================
        // PART B: 48 BRAND-NEW PRODUCTS ACROSS ALL 15 CATEGORIES
        // =====================================================================

        // --- NEW WOMEN'S FASHION & DRESSES & TRADITIONAL & JACKETS ---
        addInr("NXW-111", "Sovereign Champagne Silk Slip Dress", "WOMEN", "Women's Dresses",
            Arrays.asList("Women's Fashion", "Women's Dresses", "Luxury Fashion", "Dresses"),
            1799, 2299, 4.9, 142, 16, "NEW ARRIVAL", true, true,
            stdSizes, Arrays.asList("Champagne Gold", "Ivory", "Dusty Rose"), Silhouette.DRESS,
            "Lustrous 22-momme champagne mulberry silk slip dress with bias-cut drape and delicate French seams.",
            "Fabric: 100% Mulberry Silk | Cut: Bias Midi | Neckline: Soft Cowl");

        addInr("NXW-112", "Corset Noir Evening Midi Dress", "WOMEN", "Women's Dresses",
            Arrays.asList("Women's Fashion", "Women's Dresses", "Luxury Fashion", "Dresses"),
            2299, 2899, 4.9, 89, 11, "TRENDING", true, true,
            stdSizes, Arrays.asList("Charcoal", "Burgundy", "Ivory"), Silhouette.DRESS,
            "Sculpted boned-bodice cocktail dress paired with a flowing crepe A-line skirt.",
            "Fabric: Structured Crepe & Satin | Closure: Concealed Zip | Occasion: Black Tie");

        addInr("NXW-113", "Belgravia Pleated Faux-Leather Midi Skirt", "WOMEN", "Women's Fashion",
            Arrays.asList("Women's Fashion", "Casual Wear", "Skirts"),
            1299, 1649, 4.7, 76, 18, "BESTSELLER", false, true,
            stdSizes, Arrays.asList("Charcoal", "Chocolate", "Burgundy"), Silhouette.SKIRT,
            "Supple butter-soft vegan leather midi skirt with crisp accordion pleating and satin lining.",
            "Material: Recycled Polyurethane Leather | Length: 31 inches");

        addInr("NXW-114", "Moto Noir Tailored Leather Jacket", "WOMEN", "Jackets & Hoodies",
            Arrays.asList("Women's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Jackets"),
            2899, 3599, 4.9, 115, 9, "TRENDING", true, true,
            stdSizes, Arrays.asList("Charcoal", "Burgundy", "Camel"), Silhouette.BLAZER,
            "Asymmetrical biker jacket with quilted shoulder panels, brushed gunmetal zips, and detachable hood.",
            "Material: Full-Grain Lambskin Finish | Hardware: Gunmetal Steel");

        addInr("NXW-115", "Blush Cashmere Cable-Knit Sweater", "WOMEN", "Jackets & Hoodies",
            Arrays.asList("Women's Fashion", "Jackets & Hoodies", "Casual Wear", "Luxury Fashion"),
            1699, 2199, 4.9, 104, 15, "NEW ARRIVAL", true, true,
            stdSizes, Arrays.asList("Dusty Rose", "Ivory", "Camel"), Silhouette.HOODIE,
            "Grade-A Inner Mongolian cashmere turtleneck knit in heritage cable stitch for cloud-soft warmth.",
            "Fabric: 100% Pure Cashmere | Gauge: 7-Gauge Cable | Care: Hand Wash Cold");

        addInr("NXW-116", "Mayfair Belted Double-Breasted Wool Coat", "WOMEN", "Jackets & Hoodies",
            Arrays.asList("Women's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Winter Wear"),
            3449, 4299, 5.0, 68, 7, "FLAGSHIP", false, true,
            stdSizes, Arrays.asList("Camel", "Charcoal", "Burgundy"), Silhouette.BLAZER,
            "Tailored longline wool-blend overcoat with storm lapels and horn button placket.",
            "Fabric: 90% Merino Wool, 10% Cashmere | Lining: Jacquard Viscose");

        addInr("NXW-117", "Maharani Crimson Zari Bridal Saree", "WOMEN", "Traditional Wear",
            Arrays.asList("Women's Fashion", "Traditional Wear", "Luxury Fashion", "Sarees"),
            4299, 4949, 5.0, 152, 6, "HERITAGE", false, true,
            oneSize, Arrays.asList("Burgundy", "Gold", "Emerald"), Silhouette.SAREE,
            "Heirloom pure silk saree woven with kadwa floral motifs and richly detailed pallu border.",
            "Weave: Pure Katan Silk | Zari: Tested Gold Zari | Includes Unstitched Blouse");

        addInr("NXW-118", "Noor Ivory Chanderi Festive Kurta Set", "WOMEN", "Traditional Wear",
            Arrays.asList("Women's Fashion", "Traditional Wear", "Casual Wear", "Kurtis & Kurtas"),
            1399, 1799, 4.8, 94, 21, "FESTIVE", true, false,
            stdSizes, Arrays.asList("Ivory", "Dusty Rose", "Sage"), Silhouette.KURTA,
            "Hand-embroidered Chanderi kurta paired with scalloped organza dupatta and straight trousers.",
            "Fabric: Chanderi Silk & Organza | Work: Tonal Aari Embroidery | Set: 3-Piece");

        addInr("NXW-119", "Atelier Ivory Organic Cotton Oxford Shirt", "WOMEN", "T-Shirts",
            Arrays.asList("Women's Fashion", "T-Shirts", "Casual Wear", "Shirts"),
            799, 999, 4.7, 81, 27, "CLASSIC", false, false,
            stdSizes, Arrays.asList("Ivory", "Navy", "Dusty Rose"), Silhouette.TOP,
            "Breathable crisp everyday cotton shirt-blouse tailored for relaxed layering from studio to weekend.",
            "Fabric: 100% Organic Cotton | Fit: Relaxed | Care: Machine Wash");

        addInr("NXW-120", "Palazzo Wide-Leg Sculpt Denim Trousers", "WOMEN", "Jeans & Trousers",
            Arrays.asList("Women's Fashion", "Jeans & Trousers", "Casual Wear", "Jeans"),
            1499, 1899, 4.8, 119, 17, "NEW ARRIVAL", true, false,
            stdSizes, Arrays.asList("Indigo", "Ivory", "Charcoal"), Silhouette.TROUSER,
            "High-waisted wide-leg trousers cut from Japanese comfort-stretch denim with elongating front seams.",
            "Fabric: 99% Cotton, 1% Elastane | Fit: High-Rise Wide Leg");

        addInr("NXW-121", "Satin Wrap Evening Cocktail Dress", "WOMEN", "Women's Dresses",
            Arrays.asList("Women's Fashion", "Women's Dresses", "Dresses"),
            1699, 2199, 4.8, 64, 13, "ATELIER", true, false,
            stdSizes, Arrays.asList("Burgundy", "Emerald", "Champagne Gold"), Silhouette.DRESS,
            "Draped wrap silhouette dress featuring bishop sleeves, belted waist, and fluid midi hemline.",
            "Fabric: Heavyweight Silk-Blend Satin | Fit: Adjustable Wrap");

        addInr("NXW-122", "Parisian Tweed Jacket & Skirt Co-ord", "WOMEN", "Women's Fashion",
            Arrays.asList("Women's Fashion", "Luxury Fashion", "Co-ord Sets"),
            2399, 2999, 4.9, 58, 10, "LIMITED", false, true,
            stdSizes, Arrays.asList("Ivory", "Dusty Rose", "Charcoal"), Silhouette.BLAZER,
            "Bouclé tweed cropped jacket and tailored A-line mini skirt finished with braided trim.",
            "Fabric: Cotton-Wool Bouclé Tweed | Hardware: Brushed Gold Buttons");

        addInr("NXW-123", "Aurelia Draped Halter Silk Maxi Dress", "WOMEN", "Women's Dresses",
            Arrays.asList("Women's Fashion", "Women's Dresses", "Luxury Fashion", "Dresses"),
            2449, 2999, 4.9, 77, 8, "SIGNATURE", true, true,
            stdSizes, Arrays.asList("Burgundy", "Champagne Gold", "Navy"), Silhouette.DRESS,
            "Floor-grazing halter evening dress with keyhole back and flowing pleated skirt.",
            "Fabric: 100% Silk Georgette | Lining: Mulberry Habotai Silk");

        addInr("NXW-124", "Studio Ribbed Loungewear Track Set", "WOMEN", "Casual Wear",
            Arrays.asList("Women's Fashion", "Casual Wear", "T-Shirts", "Activewear"),
            999, 1299, 4.7, 109, 25, "STUDIO", false, false,
            stdSizes, Arrays.asList("Sage", "Dusty Rose", "Ivory"), Silhouette.TOP,
            "Soft modal-ribbed crewneck pullover and relaxed drawstring jogger pants for travel and lounge.",
            "Fabric: 92% Tencel Modal, 8% Elastane | Fit: Relaxed Lounge");

        // --- NEW MEN'S FASHION, SHIRTS, T-SHIRTS, JEANS, JACKETS, TRADITIONAL ---
        addInr("NXM-211", "Burgundy Merino Knit Luxury Polo T-Shirt", "MEN", "T-Shirts",
            Arrays.asList("Men's Fashion", "T-Shirts", "Casual Wear", "Luxury Fashion"),
            749, 949, 4.9, 132, 24, "NEW ARRIVAL", true, true,
            stdSizes, Arrays.asList("Burgundy", "Charcoal", "Ivory"), Silhouette.TOP,
            "Fine-gauge knitted cotton-silk polo t-shirt with structured Johnny collar and ribbed hem.",
            "Fabric: 85% Supima Cotton, 15% Silk | Knit: 16-Gauge Fine Rib");

        addInr("NXM-212", "Cognac Lambskin Moto Leather Jacket", "MEN", "Jackets & Hoodies",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Jackets"),
            3399, 4199, 5.0, 91, 6, "FLAGSHIP", true, true,
            stdSizes, Arrays.asList("Camel", "Chocolate", "Charcoal"), Silhouette.BLAZER,
            "Hand-waxed full-grain lambskin moto jacket with twin chest zip pockets and satin cupro lining.",
            "Leather: 100% Italian Lambskin | Zippers: YKK Excella Brushed Silver");

        addInr("NXM-213", "Royal Crimson Brocade Nehru Kurta Set", "MEN", "Traditional Wear",
            Arrays.asList("Men's Fashion", "Traditional Wear", "Luxury Fashion", "Kurta Sets"),
            2299, 2899, 4.9, 78, 12, "HERITAGE", true, true,
            stdSizes, Arrays.asList("Burgundy", "Gold", "Ivory"), Silhouette.KURTA,
            "Woven jacquard silk Bandhgala kurta jacket paired with crisp ivory silk straight trousers.",
            "Fabric: Banarasi Silk Brocade | Embroidery: Handcrafted Collar Zari");

        addInr("NXM-214", "Sovereign Emerald Festive Sherwani Set", "MEN", "Traditional Wear",
            Arrays.asList("Men's Fashion", "Traditional Wear", "Luxury Fashion", "Kurta Sets"),
            3199, 3999, 4.9, 64, 9, "FESTIVE", false, true,
            stdSizes, Arrays.asList("Emerald", "Ivory", "Burgundy"), Silhouette.KURTA,
            "Regal raw-silk festive kurta and tailored waistcoat finished with antique brass buttons.",
            "Fabric: Pure Raw Silk | Fit: Tailored Ethnic | Set: Kurta, Jacket & Trouser");

        addInr("NXM-215", "Milano Slim-Fit Poplin Dress Shirt", "MEN", "Men's Shirts",
            Arrays.asList("Men's Fashion", "Men's Shirts", "Formal Shirts", "Luxury Fashion"),
            1199, 1499, 4.8, 158, 22, "BESTSELLER", false, true,
            stdSizes, Arrays.asList("Ivory", "Navy", "Charcoal"), Silhouette.TOP,
            "Tailored Italian-woven cotton dress shirt with French placket and pearlized buttons.",
            "Fabric: 100% Albini Two-Fold Cotton | Fit: Slim Tailored");

        addInr("NXM-216", "Geneva Twill Cutaway Collar Formal Shirt", "MEN", "Men's Shirts",
            Arrays.asList("Men's Fashion", "Men's Shirts", "Formal Shirts"),
            1149, 1449, 4.8, 112, 26, "CLASSIC", false, false,
            stdSizes, Arrays.asList("Ivory", "Dusty Rose", "Navy"), Silhouette.TOP,
            "Breathable herringbone twill formal shirt engineered for crisp all-day suiting.",
            "Fabric: Herringbone Egyptian Cotton | Collar: Spread Cutaway");

        addInr("NXM-217", "Hamptons Madras Check Casual Shirt", "MEN", "Men's Shirts",
            Arrays.asList("Men's Fashion", "Men's Shirts", "Casual Wear", "Casual Shirts"),
            799, 999, 4.7, 97, 29, "NEW ARRIVAL", true, false,
            stdSizes, Arrays.asList("Navy", "Ivory", "Burgundy"), Silhouette.TOP,
            "Yarn-dyed brushed cotton check shirt with button-down collar and curved casual hem.",
            "Fabric: 100% Brushed Cotton | Wash: Garment Enzyme Washed");

        addInr("NXM-218", "Amalfi Chambray Resort Casual Shirt", "MEN", "Men's Shirts",
            Arrays.asList("Men's Fashion", "Men's Shirts", "Casual Wear"),
            899, 1149, 4.7, 84, 20, "RESORT", true, false,
            stdSizes, Arrays.asList("Indigo", "Ivory", "Sage"), Silhouette.TOP,
            "Lightweight Japanese cotton chambray shirt with single chest pocket and mother-of-pearl buttons.",
            "Fabric: 5oz Japanese Chambray | Fit: Tailored Casual");

        addInr("NXM-219", "Atelier Heavyweight Fleece Pullover Hoodie", "MEN", "Jackets & Hoodies",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Casual Wear", "Hoodies"),
            1299, 1649, 4.8, 141, 18, "TRENDING", true, true,
            stdSizes, Arrays.asList("Burgundy", "Charcoal", "Camel"), Silhouette.HOODIE,
            "Brushed 460gsm organic cotton fleece hoodie with tonal embroidered crest and kangaroo pocket.",
            "Fabric: 100% Organic Cotton Fleece | Fit: Relaxed Modern");

        addInr("NXM-220", "Savoy Pleated Wool Dress Trousers", "MEN", "Jeans & Trousers",
            Arrays.asList("Men's Fashion", "Jeans & Trousers", "Luxury Fashion", "Trousers"),
            1799, 2299, 4.9, 88, 16, "ATELIER", false, false,
            stdSizes, Arrays.asList("Charcoal", "Camel", "Navy"), Silhouette.TROUSER,
            "Single-pleat tailored wool-gabardine trousers with side waist adjusters and cuffed hem.",
            "Fabric: 100% Super 110s Virgin Wool | Waist: Side Tab Adjusters");

        addInr("NXM-221", "Kuro Heritage Straight Selvedge Jeans", "MEN", "Jeans & Trousers",
            Arrays.asList("Men's Fashion", "Jeans & Trousers", "Casual Wear", "Jeans"),
            1849, 2349, 4.8, 126, 21, "DENIM", true, false,
            stdSizes, Arrays.asList("Indigo", "Charcoal"), Silhouette.TROUSER,
            "14oz Kojima selvedge straight-leg denim washed once for immediate comfort.",
            "Fabric: 100% Japanese Selvedge Denim | Stitch: Chain-Stitched Hem");

        addInr("NXM-222", "Verona Double-Breasted Velvet Dinner Blazer", "MEN", "Men's Fashion",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Blazers"),
            3299, 4099, 5.0, 59, 5, "LIMITED", true, true,
            stdSizes, Arrays.asList("Burgundy", "Charcoal", "Navy"), Silhouette.BLAZER,
            "Evening peak-lapel blazer cut in Italian cotton velvet with silk-satin covered buttons.",
            "Fabric: 100% Italian Cotton Velvet | Lapel: Grosgrain Silk Peak");

        addInr("NXM-223", "Mayfair Two-Button Navy Worsted Suit", "MEN", "Men's Fashion",
            Arrays.asList("Men's Fashion", "Luxury Fashion", "Suits"),
            4199, 4899, 4.9, 73, 7, "CLASSIC", false, true,
            stdSizes, Arrays.asList("Navy", "Charcoal", "Burgundy"), Silhouette.BLAZER,
            "Timeless two-piece business & evening suit in breathable high-twist tropical wool.",
            "Fabric: Super 120s High-Twist Wool | Lining: Full Bemberg Cupro");

        addInr("NXM-224", "Essential Supima Crewneck T-Shirt Trio Pack", "MEN", "T-Shirts",
            Arrays.asList("Men's Fashion", "T-Shirts", "Casual Wear"),
            799, 999, 4.8, 210, 32, "BESTSELLER", false, true,
            stdSizes, Arrays.asList("Ivory", "Charcoal", "Burgundy"), Silhouette.TOP,
            "Three-pack of long-staple Supima cotton crewnecks in Ivory, Charcoal, and Deep Burgundy.",
            "Fabric: 240gsm Supima Jersey | Pack: 3 Essential T-Shirts");

        // --- NEW FOOTWEAR (SHOES & SNEAKERS) ---
        addInr("NXF-307", "Cortina Crimson-Trim Leather Court Sneakers", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Casual Wear", "Men's Fashion", "Sneakers"),
            1899, 2399, 4.9, 168, 19, "TRENDING", true, true,
            shoeSizes, Arrays.asList("Ivory", "Burgundy", "Charcoal"), Silhouette.SHOE_SNEAKER,
            "Architectural low-top Nappa leather sneakers accented with crimson heel tab and stitched cupsole.",
            "Upper: Full-Grain Calfskin | Lining: Breathable Leather | Sole: Translucent Rubber");

        addInr("NXF-308", "Monza Suede & Mesh Heritage Runners", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Casual Wear", "Sneakers"),
            1599, 1999, 4.8, 121, 16, "NEW ARRIVAL", true, false,
            shoeSizes, Arrays.asList("Camel", "Ivory", "Charcoal"), Silhouette.SHOE_SNEAKER,
            "Retro-inspired Italian suede and technical mesh trainers with sculpted Vibram outsole.",
            "Upper: Italian Suede & Nylon Mesh | Sole: Vibram Traction");

        addInr("NXF-309", "Sovereign Cap-Toe Leather Derby Shoes", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Men's Fashion", "Shoes & Sneakers", "Luxury Fashion", "Formal Shoes"),
            2799, 3499, 4.9, 86, 10, "ATELIER", false, false,
            shoeSizes, Arrays.asList("Chocolate", "Charcoal"), Silhouette.SHOE_FORMAL,
            "Blake-stitched French calfskin Derby shoes with sleek chisel toe for tailored suiting.",
            "Upper: French Box Calf | Sole: Closed-Channel Leather");

        addInr("NXF-310", "Belgrave Suede Penny Dress Loafers", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Men's Fashion", "Shoes & Sneakers", "Casual Wear", "Formal Shoes"),
            2199, 2799, 4.8, 94, 13, "BESTSELLER", true, true,
            shoeSizes, Arrays.asList("Burgundy", "Chocolate", "Camel"), Silhouette.SHOE_FORMAL,
            "Unlined water-repellent suede penny loafers built with flexible moccasin construction.",
            "Upper: Repello Calf Suede | Construction: Hand-Sewn Apron");

        addInr("NXF-311", "Tuscany Stacked-Heel Leather Combat Boots", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Jackets & Hoodies", "Luxury Fashion", "Boots"),
            3199, 3999, 4.8, 72, 8, "LIMITED", false, true,
            shoeSizes, Arrays.asList("Charcoal", "Chocolate", "Burgundy"), Silhouette.SHOE_BOOT,
            "Lace-up calfskin ankle boots with side-zip entry and winter-ready lugged sole.",
            "Upper: Full-Grain Calfskin | Sole: Goodyear Commando Lug");

        addInr("NXF-312", "Riviera Ankle-Strap Satin Stiletto Heels", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Women's Fashion", "Shoes & Sneakers", "Luxury Fashion", "Heels"),
            1999, 2499, 4.9, 88, 12, "NEW ARRIVAL", true, true,
            shoeSizes, Arrays.asList("Dusty Rose", "Champagne Gold", "Burgundy"), Silhouette.SHOE_HEEL,
            "Delicate silk-satin evening sandals with cushioned leather footbed and 85mm stiletto heel.",
            "Upper: Silk Satin & Kid Leather | Heel: 85mm");

        addInr("NXF-313", "Amalfi Woven Leather Slide Sandals", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Women's Fashion", "Shoes & Sneakers", "Casual Wear", "Sandals"),
            899, 1199, 4.7, 79, 22, "RESORT", true, false,
            shoeSizes, Arrays.asList("Camel", "Ivory", "Chocolate"), Silhouette.SHOE_SANDAL,
            "Hand-woven vegetable-tanned leather mule sandals crafted for effortless warm-weather elegance.",
            "Upper: Italian Vachetta Leather | Sole: Cushioned Leather");

        addInr("NXF-314", "Velocity Carbon-Plate Marathon Trainers", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Shoes & Sneakers", "Casual Wear", "Sports Shoes"),
            1799, 2299, 4.8, 155, 20, "PERFORMANCE", false, true,
            shoeSizes, Arrays.asList("Charcoal", "Ivory", "Burgundy"), Silhouette.SHOE_SNEAKER,
            "Featherweight engineered-mesh athletic sneakers with responsive nitrogen-infused foam.",
            "Weight: 225g | Cushioning: High-Rebound Nitrogen Foam");

        // --- NEW HANDBAGS, WATCHES, SUNGLASSES, ACCESSORIES & LUXURY ---
        addInr("NXA-408", "Chantilly Ivory Quilted Leather Crossbody", "ACCESSORIES", "Handbags",
            Arrays.asList("Women's Fashion", "Handbags", "Accessories", "Luxury Fashion"),
            1999, 2499, 4.9, 148, 11, "NEW ARRIVAL", true, true,
            oneSize, Arrays.asList("Ivory", "Champagne Gold", "Dusty Rose"), Silhouette.HANDBAG,
            "Diamond-quilted lambskin crossbody bag with antique brass turn-lock and convertible chain strap.",
            "Dimensions: 24 x 16 x 8 cm | Leather: Quilted Lambskin | Strap: Chain & Leather");

        addInr("NXA-409", "Geneve Emerald Dial Steel Chronograph Watch", "ACCESSORIES", "Watches",
            Arrays.asList("Men's Fashion", "Watches", "Accessories", "Luxury Fashion"),
            3499, 4399, 5.0, 116, 7, "FLAGSHIP", true, true,
            oneSize, Arrays.asList("Emerald", "Silver", "Charcoal"), Silhouette.WATCH,
            "316L brushed stainless steel chronograph featuring emerald sunburst dial and sapphire crystal.",
            "Movement: Swiss Ronda Chronograph | Case: 40mm 316L Steel | Water Resistance: 100m");

        addInr("NXA-410", "Sienna Cognac Italian Leather Satchel Bag", "ACCESSORIES", "Handbags",
            Arrays.asList("Women's Fashion", "Handbags", "Accessories"),
            2499, 3149, 4.8, 92, 13, "BESTSELLER", false, true,
            oneSize, Arrays.asList("Camel", "Chocolate", "Burgundy"), Silhouette.HANDBAG,
            "Supple pebbled-calfskin curved satchel with rolled top handles and zip rear pocket.",
            "Dimensions: 32 x 24 x 12 cm | Interior: Suede-Lined 3-Compartment");

        addInr("NXA-411", "Noir Structured Top-Handle Mini Tote", "ACCESSORIES", "Handbags",
            Arrays.asList("Women's Fashion", "Handbags", "Accessories", "Luxury Fashion"),
            2799, 3499, 4.9, 84, 9, "TRENDING", true, true,
            oneSize, Arrays.asList("Charcoal", "Burgundy", "Ivory"), Silhouette.HANDBAG,
            "Architectural belted mini tote bag sculpted in smooth box-calf leather with palladium hardware.",
            "Dimensions: 26 x 20 x 11 cm | Includes Detachable Shoulder Strap");

        addInr("NXA-412", "Cellini Rose-Gold Moonphase Dress Watch", "ACCESSORIES", "Watches",
            Arrays.asList("Men's Fashion", "Women's Fashion", "Watches", "Accessories", "Luxury Fashion"),
            3899, 4799, 5.0, 67, 5, "LIMITED", false, true,
            oneSize, Arrays.asList("Champagne Gold", "Chocolate", "Ivory"), Silhouette.WATCH,
            "18k rose-gold PVD moonphase calendar watch with alligator-grain brown leather strap.",
            "Movement: Swiss Moonphase Quartz | Case: 39mm | Crystal: Domed Sapphire");

        addInr("NXA-413", "Obsidian Minimalist Sapphire Dress Watch", "ACCESSORIES", "Watches",
            Arrays.asList("Men's Fashion", "Watches", "Accessories"),
            2299, 2899, 4.8, 103, 14, "CLASSIC", false, false,
            oneSize, Arrays.asList("Charcoal", "Silver", "Navy"), Silhouette.WATCH,
            "Ultra-thin 6.8mm matte obsidian dial dress timepiece with Italian Milanese mesh band.",
            "Case: 38mm Brushed Steel | Thickness: 6.8mm | Crystal: Anti-Reflective Sapphire");

        addInr("NXA-414", "Riviera Gold-Frame Aviator Sunglasses", "ACCESSORIES", "Sunglasses",
            Arrays.asList("Sunglasses", "Accessories", "Men's Fashion", "Casual Wear"),
            999, 1299, 4.9, 129, 19, "BESTSELLER", true, true,
            oneSize, Arrays.asList("Champagne Gold", "Navy", "Charcoal"), Silhouette.SUNGLASSES,
            "Featherweight titanium aviator sunglasses fitted with gradient slate polarized UV400 lenses.",
            "Frame: Japanese Titanium | Lenses: Polarized Gradient UV400");

        addInr("NXA-415", "Capri Noir Square Acetate Sunglasses", "ACCESSORIES", "Sunglasses",
            Arrays.asList("Sunglasses", "Accessories", "Women's Fashion", "Luxury Fashion"),
            1199, 1499, 4.8, 95, 15, "NEW ARRIVAL", true, false,
            oneSize, Arrays.asList("Charcoal", "Chocolate", "Burgundy"), Silhouette.SUNGLASSES,
            "Sculpted oversized Italian acetate frames with beveled temples and anti-glare tint.",
            "Frame: Mazzucchelli Bio-Acetate | Protection: 100% UVA/UVB");

        addInr("NXA-416", "Atelier 18k Gold & Diamond Hoop Earrings", "ACCESSORIES", "Accessories",
            Arrays.asList("Women's Fashion", "Accessories", "Luxury Fashion", "Fine Jewelry"),
            849, 1099, 4.9, 87, 12, "GIFT EDIT", true, true,
            oneSize, Arrays.asList("Champagne Gold", "Ivory"), Silhouette.JEWELRY,
            "Hand-polished 18k gold vermeil huggie hoops set with ethically sourced pavé crystals.",
            "Metal: 18k Gold Vermeil | Clasp: Hinged Snap Post");

        addInr("NXA-417", "Lumière Freshwater Pearl Bracelet", "ACCESSORIES", "Accessories",
            Arrays.asList("Women's Fashion", "Accessories", "Fine Jewelry"),
            499, 649, 4.8, 74, 18, "CLASSIC", false, false,
            oneSize, Arrays.asList("Ivory", "Champagne Gold", "Dusty Rose"), Silhouette.JEWELRY,
            "Hand-knotted freshwater luster pearls finished with an engraved burgundy enamel clasp.",
            "Length: 18cm Adjustable | Stone: AAA Freshwater Pearl");

        addInr("NXA-418", "atelier Sauvage Bergamot & Amber Parfum", "ACCESSORIES", "Accessories",
            Arrays.asList("Men's Fashion", "Accessories", "Luxury Fashion", "Fragrance"),
            949, 1199, 4.9, 134, 16, "SIGNATURE", true, true,
            Arrays.asList("50 ml", "100 ml"),
            Arrays.asList("Charcoal", "Silver"), Silhouette.PERFUME,
            "Crisp Calabrian bergamot layered over Sichuan pepper, ambroxan, and warm cedarwood.",
            "Concentration: Eau de Parfum | Top: Bergamot | Base: Ambergris & Cedar");

        addInr("NXA-419", "Noir Intense Velvet Oud Extrait 100ml", "ACCESSORIES", "Accessories",
            Arrays.asList("Accessories", "Fashion Accessories", "Luxury Fashion", "Fragrance"),
            999, 1299, 5.0, 91, 10, "LIMITED", false, true,
            Arrays.asList("100 ml"),
            Arrays.asList("Charcoal", "Champagne Gold"), Silhouette.PERFUME,
            "Opulent night extrait combining black truffle, smoked incense, dark patchouli, and aged oud.",
            "Concentration: Extrait de Parfum 28% | Bottle: Smoked Flacon");

        // =====================================================================
        // PART C: ADDITIONAL 6 CURATED PRODUCTS WITH DEDICATED STUDIO IMAGERY
        // =====================================================================
        addInr("NXW-125", "Sienna Pleated Cashmere Midi Skirt", "WOMEN", "Women's Fashion",
            Arrays.asList("Women's Fashion", "Casual Wear", "Luxury Fashion", "Skirts"),
            1499, 1899, 4.9, 62, 14, "NEW ARRIVAL", true, true,
            stdSizes, Arrays.asList("Camel", "Ivory", "Burgundy"), Silhouette.SKIRT,
            "Brushed Inner Mongolian cashmere A-line pleated midi skirt with softly structured high waist.",
            "Fabric: 100% Grade-A Cashmere | Length: 32 inches | Care: Dry Clean Only");

        addInr("NXW-126", "Valentina Silk Bow-Tie Blouse", "WOMEN", "Shirts & T-Shirts",
            Arrays.asList("Women's Fashion", "Shirts & T-Shirts", "Luxury Fashion", "Shirts"),
            1399, 1749, 4.8, 79, 17, "ATELIER", true, false,
            stdSizes, Arrays.asList("Dusty Rose", "Ivory", "Burgundy"), Silhouette.TOP,
            "Lustrous dusty-rose mulberry silk crepe blouse featuring a fluid pussy-bow collar and pearl buttons.",
            "Fabric: 100% 19-Momme Mulberry Silk | Cuffs: French Mother-of-Pearl");

        addInr("NXM-225", "Savile Navy Double-Breasted Linen Blazer", "MEN", "Men's Fashion",
            Arrays.asList("Men's Fashion", "Jackets & Hoodies", "Luxury Fashion", "Blazers"),
            2799, 3499, 4.9, 84, 11, "NEW ARRIVAL", true, true,
            stdSizes, Arrays.asList("Navy", "Charcoal", "Camel"), Silhouette.BLAZER,
            "Unstructured European linen double-breasted peak-lapel blazer tailored with horn buttons.",
            "Fabric: 100% Belgian Linen | Lining: Half-Lined Bemberg | Fit: Modern Tailored");

        addInr("NXF-315", "Noir Patent Sculpted Strap Heels", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Women's Fashion", "Shoes & Sneakers", "Luxury Fashion", "Heels"),
            2099, 2599, 4.9, 67, 11, "TRENDING", true, true,
            shoeSizes, Arrays.asList("Charcoal", "Burgundy"), Silhouette.SHOE_HEEL,
            "Glossy Italian patent-leather heeled sandals with architectural arched strap and 85mm stiletto heel.",
            "Upper: Italian Patent Calfskin | Heel Height: 85mm | Sole: Buffed Leather");

        addInr("NXF-316", "Belgravia Black Nappa Pointed Pumps", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Women's Fashion", "Shoes & Sneakers", "Luxury Fashion", "Heels"),
            1899, 2399, 4.8, 93, 15, "CLASSIC", false, true,
            shoeSizes, Arrays.asList("Charcoal", "Chocolate", "Burgundy"), Silhouette.SHOE_HEEL,
            "Timeless pointed-toe court pumps crafted in supple black Nappa leather with tan calfskin lining.",
            "Upper: Full-Grain Nappa Leather | Heel: 80mm Slim Stiletto | Origin: Italy");

        addInr("NXF-317", "Crimson Court Leather High-Top Sneakers", "FOOTWEAR", "Shoes & Sneakers",
            Arrays.asList("Men's Fashion", "Shoes & Sneakers", "Casual Wear", "Sneakers"),
            2199, 2799, 4.9, 138, 18, "TRENDING", true, true,
            shoeSizes, Arrays.asList("Burgundy", "Ivory", "Charcoal"), Silhouette.SHOE_SNEAKER,
            "Heritage high-top court sneakers combining crimson tumbled calfskin overlays with cushioned ankle collar.",
            "Upper: Full-Grain Tumbled Leather | Outsole: Cupsole Rubber | Padded Collar");
    }

    private void addInr(String sku, String name, String department, String subcategory, List<String> tags,
                        int inrPrice, int inrOriginalPrice, double rating, int reviewCount, int stockQty,
                        String badge, boolean newArrival, boolean trending,
                        List<String> sizes, List<String> colors, Silhouette silhouette,
                        String description, String specs) {
        if (inrPrice <= 0 || inrPrice >= 5000 || inrOriginalPrice >= 5000) {
            throw new IllegalArgumentException("Product " + sku + " price must be below ₹5,000.");
        }
        catalog.add(new ProductItem(
            sku, name, department, subcategory, tags, inrPrice, inrOriginalPrice,
            rating, reviewCount, stockQty, badge, newArrival, trending,
            sizes, colors, silhouette, description, specs
        ));
    }

    private int priceOf(String sku, int fallbackInr) {
        ProductItem p = findBySku(sku);
        return p != null ? p.getPrice() : fallbackInr;
    }

    private void seedOrders() {
        int p1 = priceOf("NXW-102", 3499);
        int p2 = priceOf("NXW-105", 1099);
        OrderPreview o1 = new OrderPreview(
            "NX-8924", "sophia_laurent", "Sophia Laurent",
            "842 Linking Road, Bandra West", "Mumbai", "400050",
            "Private Client Card", "Pending", p1 + p2
        );
        o1.setCreatedAt("Dec 01, 2026 • 10:15");
        o1.setPaymentStatus("Pending");
        o1.getItems().add(new OrderLinePreview("Kaveri Zari Banarasi Silk Saree", "One Size", "Burgundy", 1, p1));
        o1.getItems().add(new OrderLinePreview("Atelier Satin Pleated Midi Skirt", "S", "Dusty Rose", 1, p2));

        int p3 = priceOf("NXM-202", 4499);
        OrderPreview o2 = new OrderPreview(
            "NX-8923", "aarav_mehta", "Aarav Mehta",
            "14 Marine Drive, Suite 4", "Mumbai", "400020",
            "UPI / Digital Wallet", "Processing", p3
        );
        o2.setCreatedAt("Nov 30, 2026 • 16:40");
        o2.setPaymentStatus("Paid");
        o2.getItems().add(new OrderLinePreview("Monaco Three-Piece Charcoal Wool Suit", "L", "Charcoal", 1, p3));

        int p4 = priceOf("NXW-101", 1999);
        int p5 = priceOf("NXA-403", 799);
        OrderPreview o3 = new OrderPreview(
            "NX-8921", "alex_customer", "Alex Mercer",
            "725 Indiranagar 100ft Rd", "Bengaluru", "560038",
            "Private Client Card", "Shipped", p4 + p5
        );
        o3.setCreatedAt("Nov 28, 2026 • 14:20");
        o3.setPaymentStatus("Paid");
        o3.getItems().add(new OrderLinePreview("Étoile Silk Burgundy Midi Dress", "M", "Burgundy", 1, p4));
        o3.getItems().add(new OrderLinePreview("Solstice Tortoiseshell Acetate Sunglasses", "One Size", "Chocolate", 1, p5));

        int p6 = priceOf("NXM-201", 2999);
        OrderPreview o4 = new OrderPreview(
            "NX-8920", "varshith", "Varshith Rao",
            "450 Jubilee Hills Road No. 36", "Hyderabad", "500033",
            "UPI / Digital Wallet", "Confirmed", p6
        );
        o4.setCreatedAt("Nov 26, 2026 • 11:05");
        o4.setPaymentStatus("Paid");
        o4.getItems().add(new OrderLinePreview("Savile Burgundy Wool Tailored Blazer", "L", "Burgundy", 1, p6));

        int p7 = priceOf("NXA-402", 2799);
        int p8 = priceOf("NXF-301", 1799);
        OrderPreview o5 = new OrderPreview(
            "NX-8912", "elena_rostova", "Elena Rostova",
            "210 Khan Market Suite", "New Delhi", "110003",
            "Credit / Debit Card", "Delivered", p7 + p8
        );
        o5.setCreatedAt("Nov 21, 2026 • 15:10");
        o5.setPaymentStatus("Paid");
        o5.getItems().add(new OrderLinePreview("Aura Champagne Dress Watch 38mm", "One Size", "Champagne Gold", 1, p7));
        o5.getItems().add(new OrderLinePreview("Rosé Suede Pointed Block Heels", "UK 6", "Burgundy", 1, p8));

        int p9 = priceOf("NXA-401", 2299);
        OrderPreview o6 = new OrderPreview(
            "NX-7419", "alex_customer", "Alex Mercer",
            "725 Indiranagar 100ft Rd", "Bengaluru", "560038",
            "Private Client Card", "Delivered", p9
        );
        o6.setCreatedAt("Nov 14, 2026 • 09:42");
        o6.setPaymentStatus("Paid");
        o6.getItems().add(new OrderLinePreview("Marquise Burgundy Structured Tote Bag", "One Size", "Burgundy", 1, p9));

        int p10 = priceOf("NXF-302", 1699);
        OrderPreview o7 = new OrderPreview(
            "NX-7404", "marcus_vance", "Marcus Vance",
            "900 Koregaon Park Lane 7", "Pune", "411001",
            "Cash on Delivery", "Cancelled", p10
        );
        o7.setCreatedAt("Nov 08, 2026 • 18:05");
        o7.setPaymentStatus("Refunded");
        o7.getItems().add(new OrderLinePreview("Veloce Minimalist Calfskin Sneakers", "UK 9", "Ivory", 1, p10));

        sampleOrders.add(o1);
        sampleOrders.add(o2);
        sampleOrders.add(o3);
        sampleOrders.add(o4);
        sampleOrders.add(o5);
        sampleOrders.add(o6);
        sampleOrders.add(o7);
    }

    public List<ProductItem> getSampleProducts() {
        List<ProductItem> activeList = new ArrayList<>();
        for (ProductItem p : catalog) {
            if (p.isActive()) {
                activeList.add(p);
            }
        }
        return activeList;
    }

    public List<ProductItem> getAllAdminProducts() {
        return new ArrayList<>(catalog);
    }

    public List<String> getSubcategoriesForDepartment(String department) {
        Set<String> merged = new LinkedHashSet<>();
        merged.add("All");
        if ("WOMEN".equalsIgnoreCase(department)) merged.addAll(WOMEN_SUBCATEGORIES);
        else if ("MEN".equalsIgnoreCase(department)) merged.addAll(MEN_SUBCATEGORIES);
        else if ("FOOTWEAR".equalsIgnoreCase(department)) merged.addAll(FOOTWEAR_SUBCATEGORIES);
        else if ("ACCESSORIES".equalsIgnoreCase(department)) merged.addAll(ACCESSORIES_SUBCATEGORIES);
        else merged.addAll(STORE_CATEGORIES);

        for (CategoryRecord cat : categories) {
            boolean sameDept = "ALL".equalsIgnoreCase(department)
                || ("WOMEN".equalsIgnoreCase(department) && "WOMEN".equalsIgnoreCase(cat.getGender()))
                || ("MEN".equalsIgnoreCase(department) && "MEN".equalsIgnoreCase(cat.getGender()))
                || (("FOOTWEAR".equalsIgnoreCase(department) || "ACCESSORIES".equalsIgnoreCase(department)) && "OTHER".equalsIgnoreCase(cat.getGender()));
            if (sameDept) {
                if (cat.isActive()) {
                    merged.add(cat.getName());
                } else {
                    merged.remove(cat.getName());
                }
            }
        }
        return new ArrayList<>(merged);
    }

    public ProductItem findBySku(String sku) {
        for (ProductItem p : catalog) {
            if (p.getSku().equalsIgnoreCase(sku)) return p;
        }
        return null;
    }

    public ProductItem addSampleProduct(String name, String department, String subcategory,
                                        int priceInr, int stockQty, String description) {
        return createAdminProduct(
            null, name, "NEXUS LUXE", department, department, subcategory,
            0, priceInr, Arrays.asList("S", "M", "L", "XL"),
            Arrays.asList("Burgundy", "Dusty Rose", "Ivory"),
            stockQty, null, true, true, false, description
        );
    }

    public ProductItem createAdminProduct(String customSku, String name, String brand, String gender,
                                          String department, String subcategory, int originalPriceInr,
                                          int sellingPriceInr, List<String> sizes, List<String> colors,
                                          int stockQty, String customImagePath, boolean active,
                                          boolean newArrival, boolean bestSeller, String description) {
        if (sellingPriceInr <= 0 || sellingPriceInr >= 5000 || originalPriceInr >= 5000) {
            throw new IllegalArgumentException("Product price must be below ₹5,000.");
        }
        String dept = (department == null || department.trim().isEmpty()) ? "WOMEN" : department.trim().toUpperCase(Locale.ROOT);
        if ("OTHER".equalsIgnoreCase(dept)) {
            String subL = subcategory == null ? "" : subcategory.toLowerCase(Locale.ROOT);
            if (subL.contains("shoe") || subL.contains("sneaker") || subL.contains("heel")
                || subL.contains("boot") || subL.contains("sandal") || subL.contains("footwear")) {
                dept = "FOOTWEAR";
            } else if (subL.contains("shirt") || subL.contains("jean") || subL.contains("trouser")
                || subL.contains("jacket") || subL.contains("hoodie") || subL.contains("t-shirt")) {
                dept = "MEN".equalsIgnoreCase(gender) ? "MEN" : ("WOMEN".equalsIgnoreCase(gender) ? "WOMEN" : "MEN");
            } else if (subL.contains("dress")) {
                dept = "WOMEN";
            } else {
                dept = "ACCESSORIES";
            }
        }
        String prefix = "NXF-";
        if ("WOMEN".equals(dept)) prefix = "NXW-";
        else if ("MEN".equals(dept)) prefix = "NXM-";
        else if ("ACCESSORIES".equals(dept)) prefix = "NXA-";
        String sku = (customSku != null && !customSku.trim().isEmpty()) ? customSku.trim().toUpperCase(Locale.ROOT)
            : prefix + (101 + catalog.size());
        while (findBySku(sku) != null) {
            sku = prefix + (200 + catalog.size() + (int) (System.nanoTime() % 900));
        }

        Silhouette sil = inferSilhouette(dept, subcategory);

        List<String> resolvedSizes = (sizes != null && !sizes.isEmpty()) ? sizes
            : ("FOOTWEAR".equals(dept) ? Arrays.asList("UK 6", "UK 7", "UK 8", "UK 9")
                : ("ACCESSORIES".equals(dept) ? Arrays.asList("One Size") : Arrays.asList("S", "M", "L", "XL")));
        List<String> resolvedColors = (colors != null && !colors.isEmpty()) ? colors
            : Arrays.asList("Burgundy", "Dusty Rose", "Ivory");

        String badge = bestSeller ? "BESTSELLER" : (newArrival ? "NEW ARRIVAL" : "ATELIER");
        List<String> tags = new ArrayList<>();
        tags.add(subcategory);
        if ("WOMEN".equals(dept)) tags.add("Women's Fashion");
        if ("MEN".equals(dept)) tags.add("Men's Fashion");
        if ("FOOTWEAR".equals(dept)) tags.add("Shoes & Sneakers");
        if ("ACCESSORIES".equals(dept)) tags.add("Accessories");

        ProductItem item = new ProductItem(
            sku, name.trim(), dept, subcategory,
            tags, Math.max(1, sellingPriceInr), Math.max(0, originalPriceInr),
            4.8, 12, Math.max(0, stockQty), badge, newArrival, bestSeller,
            resolvedSizes, resolvedColors, sil,
            (description == null || description.trim().isEmpty())
                ? "Curated NEXUS LUXE fashion addition crafted with signature atelier tailoring."
                : description.trim(),
            "Brand: " + ((brand == null || brand.trim().isEmpty()) ? "NEXUS LUXE" : brand.trim())
                + " | SKU: " + sku + " | Department: " + dept + " | Category: " + subcategory
        );
        item.setBrand(brand);
        item.setGender(gender == null || gender.trim().isEmpty() ? dept : gender);
        item.setBestSeller(bestSeller);
        item.setActive(active);
        if (customImagePath != null && !customImagePath.trim().isEmpty()) {
            item.setCustomImagePath(customImagePath.trim());
        }
        catalog.add(0, item);

        if (isDatabaseAvailable()) {
            productDAO.saveProduct(toEntity(item));
        }
        return item;
    }

    public boolean updateAdminProduct(ProductItem item) {
        if (item == null) return false;
        if (isDatabaseAvailable()) {
            return productDAO.updateProduct(toEntity(item));
        }
        return true;
    }

    public boolean deleteProduct(String sku) {
        ProductItem target = findBySku(sku);
        if (target == null) return false;
        if (isDatabaseAvailable()) {
            productDAO.deleteProduct(sku);
        }
        return catalog.remove(target);
    }

    // --- Cart Operations (Size & Color aware) ---
    public List<CartLine> getCart(String username) {
        return mockCarts.computeIfAbsent(key(username), k -> new ArrayList<>());
    }

    public void addToCart(String username, ProductItem product, int quantity) {
        if (product == null) return;
        String defSize = product.getSizes().isEmpty() ? "Standard" : product.getSizes().get(0);
        String defColor = product.getColors().isEmpty() ? "Burgundy" : product.getColors().get(0);
        addToCart(username, product, defSize, defColor, quantity);
    }

    public void addToCart(String username, ProductItem product, String size, String color, int quantity) {
        if (product == null || quantity <= 0) return;
        String s = (size == null || size.isEmpty()) ? "Standard" : size;
        String c = (color == null || color.isEmpty()) ? "Burgundy" : color;
        for (CartLine line : getCart(username)) {
            if (line.getProduct().getSku().equals(product.getSku())
                && line.getSelectedSize().equalsIgnoreCase(s)
                && line.getSelectedColor().equalsIgnoreCase(c)) {
                line.setQuantity(line.getQuantity() + quantity);
                return;
            }
        }
        getCart(username).add(new CartLine(product, s, c, quantity));
    }

    public void updateCartQuantity(String username, CartLine target, int quantity) {
        List<CartLine> cart = getCart(username);
        if (quantity <= 0) {
            cart.remove(target);
        } else {
            target.setQuantity(quantity);
        }
    }

    public void removeCartLine(String username, CartLine target) {
        getCart(username).remove(target);
    }

    public int getCartCount(String username) {
        int total = 0;
        for (CartLine item : getCart(username)) total += item.getQuantity();
        return total;
    }

    public int getCartSubtotal(String username) {
        int sum = 0;
        for (CartLine item : getCart(username)) sum += item.getLineTotal();
        return sum;
    }

    public int getCartSavings(String username) {
        int sum = 0;
        for (CartLine item : getCart(username)) sum += item.getLineSavings();
        return sum;
    }

    // --- Wishlist ---
    public Set<String> getWishlistSkus(String username) {
        return mockWishlists.computeIfAbsent(key(username), k -> new LinkedHashSet<>());
    }

    public boolean isInWishlist(String username, String sku) {
        return getWishlistSkus(username).contains(sku);
    }

    public boolean toggleWishlist(String username, String sku) {
        Set<String> set = getWishlistSkus(username);
        if (set.contains(sku)) {
            set.remove(sku);
            return false;
        }
        set.add(sku);
        return true;
    }

    public List<ProductItem> getWishlistProducts(String username) {
        List<ProductItem> list = new ArrayList<>();
        for (String sku : getWishlistSkus(username)) {
            ProductItem p = findBySku(sku);
            if (p != null) list.add(p);
        }
        return list;
    }

    // --- Checkout & Orders (INR + DB Persistence when Online) ---
    public OrderPreview submitPreviewOrder(String username, String recipientName, String streetAddress,
                                           String city, String postalCode, String paymentMethod) {
        return submitPreviewOrder(username, recipientName, streetAddress, city, postalCode, paymentMethod, null);
    }

    public OrderPreview submitPreviewOrder(String username, String recipientName, String streetAddress,
                                           String city, String postalCode, String paymentMethod, String couponCode) {
        List<CartLine> cart = getCart(username);
        if (cart.isEmpty()) return null;

        int subtotal = getCartSubtotal(username);
        int discount = 0;
        String appliedCode = "";
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            CouponValidationResult check = validateCoupon(couponCode.trim(), subtotal);
            if (check.valid) {
                discount = check.discountAmount;
                appliedCode = check.coupon.getCode();
            }
        }
        int total = Math.max(1, subtotal - discount);
        String orderNum = "NX-" + orderSeq.incrementAndGet();

        OrderPreview preview = new OrderPreview(
            orderNum, username, recipientName, streetAddress, city, postalCode,
            paymentMethod, "Confirmed", total
        );
        preview.setAppliedCouponCode(appliedCode);
        preview.setDiscountAmount(discount);

        Order dbOrder = new Order(
            orderNum, 0, username, recipientName, streetAddress, city, postalCode,
            paymentMethod, "Confirmed", subtotal, discount, total, appliedCode
        );

        for (CartLine line : cart) {
            preview.getItems().add(new OrderLinePreview(
                line.getProduct().getName(), line.getSelectedSize(), line.getSelectedColor(),
                line.getQuantity(), line.getLineTotal()));

            dbOrder.addItem(new OrderItem(
                0, line.getProduct().getSku(), line.getProduct().getName(),
                line.getSelectedSize(), line.getSelectedColor(),
                line.getQuantity(), line.getProduct().getPrice()
            ));

            ProductItem prod = line.getProduct();
            int curSizeQty = prod.getStockForSize(line.getSelectedSize());
            if (curSizeQty > 0) {
                prod.setStockForSize(line.getSelectedSize(), Math.max(0, curSizeQty - line.getQuantity()));
            } else {
                prod.setStockQty(Math.max(0, prod.getStockQty() - line.getQuantity()));
            }
        }

        if (isDatabaseAvailable()) {
            try {
                orderService.placeOrder(dbOrder);
            } catch (Throwable ignored) {
            }
        }

        sampleOrders.add(0, preview);
        cart.clear();
        return preview;
    }

    public boolean updateOrderStatus(String orderNumber, String newStatus) {
        for (OrderPreview o : sampleOrders) {
            if (o.getOrderNumber().equalsIgnoreCase(orderNumber)) {
                o.setStatus(newStatus);
                if (isDatabaseAvailable()) {
                    orderDAO.updateStatusAndPayment(orderNumber, o.getStatus(), o.getPaymentStatus());
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateOrderPaymentStatus(String orderNumber, String newPayStatus) {
        for (OrderPreview o : sampleOrders) {
            if (o.getOrderNumber().equalsIgnoreCase(orderNumber)) {
                o.setPaymentStatus(newPayStatus);
                if (isDatabaseAvailable()) {
                    orderDAO.updateStatusAndPayment(orderNumber, o.getStatus(), o.getPaymentStatus());
                }
                return true;
            }
        }
        return false;
    }

    public List<OrderPreview> getOrdersForCustomer(String username) {
        List<OrderPreview> result = new ArrayList<>();
        for (OrderPreview o : sampleOrders) {
            if (o.getCustomerUsername() != null && o.getCustomerUsername().equalsIgnoreCase(username)) {
                result.add(o);
            }
        }
        return result;
    }

    public List<OrderPreview> getAllSampleOrders() {
        return new ArrayList<>(sampleOrders);
    }

    public int getSampleRevenue() {
        int sum = 0;
        for (OrderPreview o : sampleOrders) {
            if (!"Cancelled".equalsIgnoreCase(o.getStatus())) {
                sum += o.getTotalAmount();
            }
        }
        return sum;
    }

    public boolean addNewsletterPreview(String email) {
        if (email == null || !email.contains("@") || !email.contains(".")) return false;
        return newsletterEmails.add(email.trim().toLowerCase());
    }

    // --- Categories Management ---
    public List<CategoryRecord> getCategories() {
        return new ArrayList<>(categories);
    }

    public CategoryRecord createCategory(String name, String description, String gender, String imagePath, boolean active) {
        String id = "CAT-" + catSeq.incrementAndGet();
        CategoryRecord c = new CategoryRecord(id, name.trim(), description.trim(), gender.toUpperCase(Locale.ROOT), imagePath, active);
        categories.add(0, c);
        if (isDatabaseAvailable()) {
            categoryDAO.saveCategory(c);
        }
        return c;
    }

    public void saveCategoryUpdate(CategoryRecord cat) {
        if (cat != null && isDatabaseAvailable()) {
            categoryDAO.saveCategory(cat);
        }
    }

    public boolean deleteCategory(String id) {
        if (isDatabaseAvailable()) {
            categoryDAO.deleteCategory(id);
        }
        return categories.removeIf(c -> c.getId().equals(id));
    }

    // --- Coupons Management & Validation ---
    public List<CouponRecord> getCoupons() {
        return new ArrayList<>(coupons);
    }

    public CouponRecord createCoupon(String code, String type, int value, int minPurchaseInr, LocalDate expiryDate, boolean active) {
        CouponRecord c = new CouponRecord("CPN-" + couponSeq.incrementAndGet(), code.trim(), type, value, minPurchaseInr, expiryDate, active);
        coupons.add(0, c);
        return c;
    }

    public boolean deleteCoupon(String id) {
        return coupons.removeIf(c -> c.getId().equals(id));
    }

    public CouponValidationResult validateCoupon(String code, int subtotalInr) {
        if (code == null || code.trim().isEmpty()) {
            return new CouponValidationResult(false, "Please enter a coupon code.", 0, null);
        }
        String norm = code.trim().toUpperCase(Locale.ROOT);
        for (CouponRecord c : coupons) {
            if (c.getCode().equals(norm)) {
                if (!c.isActive()) {
                    return new CouponValidationResult(false, "Coupon " + norm + " is currently inactive.", 0, c);
                }
                if (c.isExpired()) {
                    return new CouponValidationResult(false, "Coupon " + norm + " expired on " + c.getExpiryDate() + ".", 0, c);
                }
                if (subtotalInr < c.getMinPurchaseAmount()) {
                    return new CouponValidationResult(false, "Minimum purchase of " + ThemePalette.formatInr(c.getMinPurchaseAmount()) + " required.", 0, c);
                }
                int discount = "PERCENT".equalsIgnoreCase(c.getDiscountType())
                    ? (int) Math.round(subtotalInr * (c.getDiscountValue() / 100.0))
                    : c.getDiscountValue();
                discount = Math.min(subtotalInr - 1, Math.max(0, discount));
                return new CouponValidationResult(true, "Applied " + norm + " (-" + ThemePalette.formatInr(discount) + ")", discount, c);
            }
        }
        return new CouponValidationResult(false, "Coupon code '" + norm + "' not found.", 0, null);
    }

    // --- Customer Management (No Passwords Exposed) ---
    public List<CustomerRecord> getAllCustomerRecords() {
        return new ArrayList<>(customerRecords);
    }

    public int getCustomerOrderCount(String username) {
        int count = 0;
        for (OrderPreview o : sampleOrders) {
            if (o.getCustomerUsername() != null && o.getCustomerUsername().equalsIgnoreCase(username)) {
                count++;
            }
        }
        return count;
    }

    public int getCustomerTotalSpend(String username) {
        int sum = 0;
        for (OrderPreview o : sampleOrders) {
            if (o.getCustomerUsername() != null
                && o.getCustomerUsername().equalsIgnoreCase(username)
                && !"Cancelled".equalsIgnoreCase(o.getStatus())) {
                sum += o.getTotalAmount();
            }
        }
        return sum;
    }

    // --- Store Settings & Analytics (All in INR) ---
    public StoreSettings getStoreSettings() {
        return storeSettings;
    }

    public int getPendingOrdersCount() {
        int count = 0;
        for (OrderPreview o : sampleOrders) {
            if ("Pending".equalsIgnoreCase(o.getStatus())) count++;
        }
        return count;
    }

    public int getLowStockProductsCount() {
        int count = 0;
        for (ProductItem p : catalog) {
            if (p.getStockQty() <= 3 || p.hasLowStockSize()) count++;
        }
        return count;
    }

    public Map<String, Integer> getOrderCountByStatus() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String[] statuses = {"Pending", "Confirmed", "Processing", "Shipped", "Delivered", "Cancelled"};
        for (String s : statuses) map.put(s, 0);
        for (OrderPreview o : sampleOrders) {
            String st = o.getStatus() == null ? "Confirmed" : o.getStatus();
            map.put(st, map.getOrDefault(st, 0) + 1);
        }
        return map;
    }

    public Map<String, Integer> getRevenueByDepartment() {
        Map<String, Integer> rev = new LinkedHashMap<>();
        rev.put("WOMEN", 42500);
        rev.put("MEN", 36800);
        rev.put("FOOTWEAR", 24900);
        rev.put("ACCESSORIES", 21400);
        for (OrderPreview o : sampleOrders) {
            if ("Cancelled".equalsIgnoreCase(o.getStatus())) continue;
            for (OrderLinePreview line : o.getItems()) {
                for (ProductItem p : catalog) {
                    if (p.getName().equalsIgnoreCase(line.getProductName())) {
                        String d = p.getDepartment();
                        rev.put(d, rev.getOrDefault(d, 0) + line.getLineTotal());
                        break;
                    }
                }
            }
        }
        return rev;
    }

    public List<ProductItem> getBestSellingProducts(int limit) {
        List<ProductItem> copy = new ArrayList<>(catalog);
        copy.sort((a, b) -> Integer.compare(b.getReviewCount(), a.getReviewCount()));
        return copy.subList(0, Math.min(limit, copy.size()));
    }

    public Map<String, Integer> getWeeklySalesSeries() {
        Map<String, Integer> series = new LinkedHashMap<>();
        series.put("Mon", 14800);
        series.put("Tue", 18400);
        series.put("Wed", 16200);
        series.put("Thu", 22900);
        series.put("Fri", 27500);
        series.put("Sat", 33400);
        int todayLive = 19500;
        for (OrderPreview o : sampleOrders) {
            if (!"Cancelled".equalsIgnoreCase(o.getStatus())) todayLive += o.getTotalAmount() / 4;
        }
        series.put("Sun", todayLive);
        return series;
    }

    public Map<String, Integer> getMonthlyRevenueSeries() {
        Map<String, Integer> series = new LinkedHashMap<>();
        series.put("Jul", 118000);
        series.put("Aug", 142500);
        series.put("Sep", 164000);
        series.put("Oct", 189000);
        series.put("Nov", 224500);
        series.put("Dec", 196000 + getSampleRevenue());
        return series;
    }

    // --- UI-Only Auth Fallback ---
    public boolean isMockUsernameTaken(String username) {
        return username != null && mockUsers.containsKey(key(username));
    }

    public boolean registerMockCustomer(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) return false;
        String k = key(username);
        if (mockUsers.containsKey(k)) return false;
        User u = new User(username.trim(), "", "CUSTOMER");
        u.setUserId(mockUserSeq.getAndIncrement());
        mockUsers.put(k, u);
        mockPasswords.put(k, password);
        customerRecords.add(0, new CustomerRecord(
            "CUS-" + (1000 + u.getUserId()), u.getUsername(), u.getUsername(),
            u.getUsername() + "@nexusluxe.in", "+91 98000 00100",
            LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), "Active"
        ));
        return true;
    }

    public User loginDemoAdmin() {
        return mockUsers.get("nexus_admin");
    }

    public User authenticateMockAdmin(String identifier, String password) {
        if (identifier == null || password == null) return null;
        String k = key(identifier);
        User u = mockUsers.get(k);
        String expected = mockPasswords.get(k);
        if (u != null && "ADMIN".equalsIgnoreCase(u.getRole()) && expected != null && expected.equals(password)) {
            return u;
        }
        return null;
    }

    public User loginMockAccount(String username, String password) {
        if (username == null || password == null) return null;
        String k = key(username);
        User u = mockUsers.get(k);
        String expected = mockPasswords.get(k);
        if (u != null && expected != null && expected.equals(password)) {
            return u;
        }
        return null;
    }

    public List<User> getMockUsers() {
        return new ArrayList<>(mockUsers.values());
    }

    private String key(String username) {
        return (username == null || username.trim().isEmpty()) ? "guest" : username.trim().toLowerCase();
    }
}
