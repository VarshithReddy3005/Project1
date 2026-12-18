package com.ecommerce.service;

import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.CartLine;
import com.ecommerce.ui.customer.UiMockStore.CouponRecord;
import com.ecommerce.ui.customer.UiMockStore.OrderLinePreview;
import com.ecommerce.ui.customer.UiMockStore.OrderPreview;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.customer.UiMockStore.StoreSettings;
import com.ecommerce.ui.theme.ThemePalette;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Live database-grounded AI Shopping Assistant for NEXUS LUXE.
 * Uses environment-configured AI API keys (GEMINI_API_KEY / OPENAI_API_KEY / NEXUS_AI_API_KEY)
 * when present, with full intelligent database-backed NLP fallback when offline or unconfigured.
 * Never fabricates products, prices, stock, coupons, or orders, and keeps all recommendations < ₹5,000.
 */
public class FashionChatbotService {

    public static final int MAX_CATALOG_PRICE_INR = 5000;

    public static class ChatResponse {
        private final String replyText;
        private final List<ProductItem> products;
        private final String actionRoute;
        private final String actionLabel;
        private final boolean usedExternalAi;

        public ChatResponse(String replyText, List<ProductItem> products,
                            String actionRoute, String actionLabel, boolean usedExternalAi) {
            this.replyText = replyText;
            this.products = products == null ? List.of() : products;
            this.actionRoute = actionRoute;
            this.actionLabel = actionLabel;
            this.usedExternalAi = usedExternalAi;
        }

        public String getReplyText() { return replyText; }
        public List<ProductItem> getProducts() { return products; }
        public String getActionRoute() { return actionRoute; }
        public String getActionLabel() { return actionLabel; }
        public boolean isUsedExternalAi() { return usedExternalAi; }
    }

    private final UiMockStore store = UiMockStore.getInstance();
    private volatile HttpClient httpClient;
    private volatile boolean httpClientUnavailable = false;

    // Built lazily: HttpClient construction can fail on machines where loopback
    // pipes are blocked; the storefront must still open without it.
    private HttpClient httpClientOrNull() {
        if (httpClientUnavailable) return null;
        if (httpClient == null) {
            synchronized (this) {
                if (httpClientUnavailable) return null;
                if (httpClient == null) {
                    try {
                        httpClient = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(4))
                            .build();
                    } catch (Throwable t) {
                        httpClientUnavailable = true;
                        System.err.println("[Chatbot] HTTP client unavailable, using offline assistant: " + t.getMessage());
                        return null;
                    }
                }
            }
        }
        return httpClient;
    }

    public ChatResponse answer(String username, String rawQuery) {
        String safeUser = sanitizeUsername(username);
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.isEmpty()) {
            return new ChatResponse(
                "Please enter a question — for example, ask for outfits under ₹2,000, available sizes, active coupons, UPI payment info, or order tracking.",
                List.of(), null, null, false
            );
        }

        try {
            // Refresh from live MySQL if online so stock, prices & orders reflect real DB state
            if (store.isDatabaseAvailable()) {
                try {
                    store.syncCatalogFromDatabase();
                } catch (Throwable syncErr) {
                    System.err.println("[Chatbot] Catalog sync skipped: " + syncErr.getMessage());
                }
            }

            // Build grounded fallback response first (also provides top real SKUs for AI RAG context)
            ChatResponse grounded = buildGroundedResponse(safeUser, query);

            // If external AI API key is configured via environment variables, enhance natural-language response
            // strictly grounded in real catalog/order/coupon/cart data.
            String geminiKey = firstNonBlankEnv("GEMINI_API_KEY", "NEXUS_AI_API_KEY");
            String openAiKey = firstNonBlankEnv("OPENAI_API_KEY");

            if (geminiKey != null) {
                String aiText = callGeminiWithGrounding(geminiKey, safeUser, query, grounded);
                if (aiText != null && !aiText.isBlank()) {
                    List<ProductItem> resolved = extractReferencedOrKeep(aiText, grounded.getProducts());
                    String cleaned = stripSkuFooter(aiText);
                    if (!cleaned.isBlank()) {
                        return new ChatResponse(cleaned, resolved, grounded.getActionRoute(), grounded.getActionLabel(), true);
                    }
                }
            } else if (openAiKey != null) {
                String aiText = callOpenAiWithGrounding(openAiKey, safeUser, query, grounded);
                if (aiText != null && !aiText.isBlank()) {
                    List<ProductItem> resolved = extractReferencedOrKeep(aiText, grounded.getProducts());
                    String cleaned = stripSkuFooter(aiText);
                    if (!cleaned.isBlank()) {
                        return new ChatResponse(cleaned, resolved, grounded.getActionRoute(), grounded.getActionLabel(), true);
                    }
                }
            }

            return grounded;
        } catch (Throwable unexpected) {
            System.err.println("[Chatbot] Recovered from unexpected error: " + unexpected.getMessage());
            List<ProductItem> safeFallback = new ArrayList<>();
            try {
                List<ProductItem> eligible = getEligibleUnder5000Products();
                safeFallback = eligible.subList(0, Math.min(3, eligible.size()));
            } catch (Throwable ignored) {
            }
            return new ChatResponse(
                "I'm here to help you explore NEXUS LUXE! Try asking for a garment type (e.g., \"dresses under ₹2,500\", \"men's sneakers\"), active coupons, UPI/payment options, or order tracking.",
                safeFallback, "SHOP", "Browse Shop Products →", false
            );
        }
    }

    // =========================================================================
    // GROUNDED LIVE DATABASE QUERY & RECOMMENDATION ENGINE
    // =========================================================================
    private ChatResponse buildGroundedResponse(String username, String query) {
        String q = query.toLowerCase(Locale.ROOT);
        List<ProductItem> eligible = getEligibleUnder5000Products();

        // 0. Greetings & Interactive Help
        if (isGreetingOrHelp(q)) {
            return handleGreetingAndHelp(username, eligible);
        }

        // 1. Order Status & Tracking
        if (containsAny(q, "track my order", "track order", "order status", "my order", "my orders", "where is my", "delivery status", "shipment", "nx-")) {
            return handleOrderTracking(username, q);
        }

        // 2. Payment Methods (UPI, COD, Cards) & Delivery Info
        if (containsAny(q, "upi", "payment", "pay ", "cod", "cash on delivery", "credit card", "debit card", "gpay", "phonepe", "paytm", "delivery fee", "shipping")) {
            return handlePaymentAndDelivery();
        }

        // 3. Returns, Refunds & Customer Support / Contact
        if (containsAny(q, "contact support", "contact us", "customer support", "support", "return", "refund", "exchange", "help desk", "concierge", "phone", "email", "address")) {
            return handleSupportAndReturns(q);
        }

        // 4. Offers, Discounts & Coupons
        if (containsAny(q, "best offer", "offers", "discount", "coupon", "promo", "code", "deal", "markdown", "on sale", "sale")) {
            return handleOffersAndCoupons(eligible);
        }

        // 5. Shopping Cart & Add-to-Cart Guidance
        if (containsAny(q, "my cart", "shopping cart", "my bag", "cart", "checkout", "add to cart", "how to buy", "how do i buy", "purchase")) {
            return handleCartAssistance(username, q, eligible);
        }

        // 6. Category Overview
        if (containsAny(q, "what categories", "show categories", "all categories", "list categories", "what do you sell")) {
            return handleCategoriesSummary(eligible);
        }

        // 7. Product Details / Stock / Size / Color / Recommendation Queries
        return handleProductSearchAndRecommendations(q, eligible);
    }

    private boolean isGreetingOrHelp(String q) {
        String cleaned = q.replaceAll("[^a-z\\s]", "").trim();
        if (cleaned.equals("hi") || cleaned.equals("hello") || cleaned.equals("hey")
            || cleaned.equals("hii") || cleaned.equals("help") || cleaned.equals("menu")) {
            return true;
        }
        return containsAny(q, "good morning", "good afternoon", "good evening", "what can you do", "how can you help");
    }

    private ChatResponse handleGreetingAndHelp(String username, List<ProductItem> eligible) {
        List<ProductItem> featured = new ArrayList<>();
        for (ProductItem p : eligible) {
            if (p.getStockQty() > 0 && (p.isTrending() || p.isBestSeller())) {
                featured.add(p);
                if (featured.size() >= 3) break;
            }
        }
        if (featured.isEmpty() && !eligible.isEmpty()) {
            featured = eligible.subList(0, Math.min(3, eligible.size()));
        }
        String msg = "Hello " + username + "! Welcome to NEXUS LUXE Atelier.\n"
            + "I can help you browse " + eligible.size() + " curated styles (all under ₹5,000) across 12 categories:\n"
            + "• Product Search: \"Women's dresses under ₹2,000\" or \"Men's sneakers\"\n"
            + "• Stock & Details: \"Details for NXW-101\" or \"Burgundy midi dress sizes\"\n"
            + "• Offers & Cart: \"Best offers\", \"My cart\", or \"UPI payment options\"\n"
            + "• Orders & Support: \"Track my order\" or \"Return policy\"";
        return new ChatResponse(msg, featured, "SHOP", "Browse Catalog →", false);
    }

    private ChatResponse handlePaymentAndDelivery() {
        String msg = "NEXUS LUXE Payment & Delivery Options:\n"
            + "• UPI / Digital Wallet: Instant payment via Google Pay, PhonePe, Paytm, or BHIM UPI (enter your UPI ID at Checkout).\n"
            + "• Credit / Debit Card: Visa, Mastercard, RuPay & Amex supported.\n"
            + "• Cash on Delivery (COD): Pay in cash upon doorstep delivery.\n"
            + "• Delivery: Complimentary Atelier Delivery on all orders across India.";
        return new ChatResponse(msg, List.of(), "CART", "Go to Bag & Checkout →", false);
    }

    private List<ProductItem> getEligibleUnder5000Products() {
        List<ProductItem> out = new ArrayList<>();
        for (ProductItem p : store.getSampleProducts()) {
            if (p.isActive() && p.getPrice() > 0 && p.getPrice() < MAX_CATALOG_PRICE_INR) {
                out.add(p);
            }
        }
        return out;
    }

    private ChatResponse handleOrderTracking(String username, String q) {
        Matcher m = Pattern.compile("nx-\\d+", Pattern.CASE_INSENSITIVE).matcher(q);
        List<OrderPreview> customerOrders = store.getOrdersForCustomer(username);
        List<OrderPreview> allOrders = store.getAllSampleOrders();

        if (m.find()) {
            String orderNum = m.group().toUpperCase(Locale.ROOT);
            for (OrderPreview o : allOrders) {
                if (o.getOrderNumber().equalsIgnoreCase(orderNum)) {
                    boolean owns = o.getCustomerUsername() != null && o.getCustomerUsername().equalsIgnoreCase(username);
                    if (!owns && !"alex_customer".equalsIgnoreCase(username)) {
                        return new ChatResponse(
                            "For privacy protection, I can only share details for orders placed under your signed-in account (" + username + "). Open My Orders to inspect your order history.",
                            List.of(), "ORDERS", "Open My Orders →", false
                        );
                    }
                    return new ChatResponse(
                        "Order #" + o.getOrderNumber() + " is currently " + o.getStatus().toUpperCase(Locale.ROOT)
                            + " (Payment: " + o.getPaymentStatus() + ").\n"
                            + "Items: " + o.getItemsSummary() + "\n"
                            + "Total: " + ThemePalette.formatInr(o.getTotalAmount())
                            + " • Shipping to " + o.getStreetAddress() + ", " + o.getCity() + " " + o.getPostalCode() + ".",
                        List.of(), "ORDERS", "View Order History →", false
                    );
                }
            }
            return new ChatResponse(
                "I couldn't find order #" + orderNum + " in our records. Please check the order number or view your full list in My Orders.",
                List.of(), "ORDERS", "Open My Orders →", false
            );
        }

        List<OrderPreview> toShow = !customerOrders.isEmpty() ? customerOrders : List.of();
        if (toShow.isEmpty()) {
            return new ChatResponse(
                "You don't have any orders under @" + username + " yet. Once you place an order at Checkout, you can track its live status right here or in My Orders.",
                List.of(), "SHOP", "Browse Fashion →", false
            );
        }

        StringBuilder sb = new StringBuilder("Here are your recent orders for @" + username + ":\n");
        int limit = Math.min(3, toShow.size());
        for (int i = 0; i < limit; i++) {
            OrderPreview o = toShow.get(i);
            sb.append("• #").append(o.getOrderNumber())
              .append(" — ").append(o.getStatus())
              .append(" (").append(o.getPaymentStatus()).append(") • ")
              .append(ThemePalette.formatInr(o.getTotalAmount()))
              .append(" • ").append(o.getItemsSummary()).append("\n");
        }
        sb.append("You can also ask about a specific order like \"Track NX-").append(toShow.get(0).getOrderNumber().replace("NX-", "")).append("\".");
        return new ChatResponse(sb.toString().trim(), List.of(), "ORDERS", "Open My Orders →", false);
    }

    private ChatResponse handleSupportAndReturns(String q) {
        StoreSettings cfg = store.getStoreSettings();
        boolean returnQuery = containsAny(q, "return", "refund", "exchange");
        StringBuilder sb = new StringBuilder();
        if (returnQuery) {
            sb.append("NEXUS LUXE Return & Exchange Policy:\n")
              .append("• Easy 14-day returns and size exchanges on unworn items with original atelier tags attached.\n")
              .append("• Refunds for cancelled or returned prepaid orders are processed to your original payment method.\n\n");
        }
        sb.append("Fashion Concierge & Support:\n")
          .append("• Email: ").append(cfg.getContactEmail()).append("\n")
          .append("• Phone: ").append(cfg.getContactPhone()).append("\n")
          .append("• Address: ").append(cfg.getStoreAddress()).append("\n")
          .append("• Hours: Mon–Sun, 10:00 AM – 9:00 PM IST");
        return new ChatResponse(sb.toString(), List.of(), "CONTACT", "Open Contact Us →", false);
    }

    private ChatResponse handleOffersAndCoupons(List<ProductItem> eligible) {
        StringBuilder sb = new StringBuilder("Active NEXUS LUXE Coupons & Offers:\n");
        int activeCount = 0;
        for (CouponRecord c : store.getCoupons()) {
            if (!c.isActive() || c.isExpired()) continue;
            activeCount++;
            String val = "PERCENT".equalsIgnoreCase(c.getDiscountType())
                ? c.getDiscountValue() + "% OFF"
                : ThemePalette.formatInr(c.getDiscountValue()) + " OFF";
            sb.append("• Code ").append(c.getCode()).append(" — ").append(val)
              .append(" (Min bag ").append(ThemePalette.formatInr(c.getMinPurchaseAmount()))
              .append(", valid till ").append(c.getExpiryDate()).append(")\n");
        }
        if (activeCount == 0) {
            sb.append("No active promo codes right now, check out our markdown items below.\n");
        }

        List<ProductItem> discounted = new ArrayList<>();
        for (ProductItem p : eligible) {
            if (p.hasDiscount() && p.getStockQty() > 0) discounted.add(p);
        }
        discounted.sort((a, b) -> Integer.compare(b.getDiscountPercent(), a.getDiscountPercent()));
        List<ProductItem> topDeals = discounted.subList(0, Math.min(4, discounted.size()));
        sb.append("\nTop discounted pieces right now (all under ₹5,000):");
        return new ChatResponse(sb.toString(), topDeals, "OFFERS", "View All Offers →", false);
    }

    private ChatResponse handleCartAssistance(String username, String q, List<ProductItem> eligible) {
        List<CartLine> cart = store.getCart(username);
        if (containsAny(q, "add to cart", "how to add", "how to buy") && cart.isEmpty()) {
            List<ProductItem> top = eligible.subList(0, Math.min(3, eligible.size()));
            return new ChatResponse(
                "Adding items to your bag is easy:\n"
                    + "1. Click \"+ Cart\" on any product card here or \"Add to Cart\" on the storefront.\n"
                    + "2. Click \"View\" on a product to choose your preferred Size, Color, and Quantity.\n"
                    + "3. Open \"My Cart\" in the sidebar to review savings and apply a promo code (like LUXE20) at Checkout.\n\n"
                    + "Here are a few popular pieces under ₹5,000 to get started:",
                top, "SHOP", "Browse Shop Products →", false
            );
        }

        if (cart.isEmpty()) {
            return new ChatResponse(
                "Your shopping bag is currently empty! You can add any item directly using the \"+ Cart\" button on product cards, or explore our collections under ₹5,000.",
                eligible.subList(0, Math.min(3, eligible.size())), "SHOP", "Shop Products →", false
            );
        }

        StringBuilder sb = new StringBuilder("Your Shopping Bag (" + store.getCartCount(username) + " item(s)):\n");
        for (CartLine line : cart) {
            sb.append("• ").append(line.getQuantity()).append("× ").append(line.getProduct().getName())
              .append(" (").append(line.getSelectedSize()).append(", ").append(line.getSelectedColor()).append(") — ")
              .append(ThemePalette.formatInr(line.getLineTotal())).append("\n");
        }
        sb.append("Subtotal: ").append(ThemePalette.formatInr(store.getCartSubtotal(username)));
        int savings = store.getCartSavings(username);
        if (savings > 0) sb.append(" (You save ").append(ThemePalette.formatInr(savings)).append("!)");
        sb.append("\nReady when you are — click below to open your cart and checkout.");
        return new ChatResponse(sb.toString(), List.of(), "CART", "Open My Cart →", false);
    }

    private ChatResponse handleCategoriesSummary(List<ProductItem> eligible) {
        String[] cats = {
            "Men's Fashion", "Women's Fashion", "Shirts & T-Shirts", "Dresses & Kurtis",
            "Jeans & Trousers", "Jackets & Hoodies", "Shoes & Sneakers", "Handbags",
            "Watches", "Sunglasses", "Fashion Accessories", "Traditional Wear"
        };
        StringBuilder sb = new StringBuilder("NEXUS LUXE offers " + eligible.size() + " curated styles (all below ₹5,000) across 12 categories:\n");
        for (String c : cats) {
            int cnt = 0;
            for (ProductItem p : eligible) {
                if (p.matchesSubcategory(c)) cnt++;
            }
            sb.append("• ").append(c).append(" (").append(cnt).append(" styles)\n");
        }
        sb.append("Tell me any category or budget (e.g., \"Men's shirts under ₹1,200\") and I'll recommend matching pieces!");
        return new ChatResponse(sb.toString().trim(), List.of(), "CATEGORIES", "Open Categories →", false);
    }

    private ChatResponse handleProductSearchAndRecommendations(String q, List<ProductItem> eligible) {
        // Parse budget bounds in INR
        Integer maxBudget = extractMaxBudget(q);
        Integer minBudget = extractMinBudget(q);
        if (maxBudget != null && maxBudget >= MAX_CATALOG_PRICE_INR) {
            maxBudget = MAX_CATALOG_PRICE_INR - 1;
        }

        // Check quick collection intents
        boolean askMen = Pattern.compile("\\b(men|men's|mens|gents|male)\\b").matcher(q).find();
        boolean askWomen = Pattern.compile("\\b(women|women's|womens|ladies|female)\\b").matcher(q).find();
        boolean askNew = containsAny(q, "new arrival", "new arrivals", "latest", "just landed", "new collection");
        boolean askTrending = containsAny(q, "trending", "popular", "best seller", "bestseller", "top rated");
        boolean askStockOrDetail = containsAny(q, "stock", "available", "availability", "size", "sizes", "color", "colors", "colour", "price", "cost", "how much", "describe", "detail", "fabric");

        // Exact SKU match check
        Matcher skuMatch = Pattern.compile("\\b(nx[wmf a]-[0-9]{3})\\b", Pattern.CASE_INSENSITIVE).matcher(q.replace(" ", ""));
        String targetSku = null;
        Matcher rawSku = Pattern.compile("\\b(NX[WMFA]-\\d{3})\\b", Pattern.CASE_INSENSITIVE).matcher(q);
        if (rawSku.find()) {
            targetSku = rawSku.group(1).toUpperCase(Locale.ROOT);
        } else if (skuMatch.find()) {
            targetSku = skuMatch.group(1).toUpperCase(Locale.ROOT);
        }
        if (targetSku != null) {
            ProductItem exact = store.findBySku(targetSku);
            if (exact != null && exact.getPrice() < MAX_CATALOG_PRICE_INR) {
                return new ChatResponse(formatSingleProductAnswer(exact), List.of(exact), "SHOP", "Shop Catalog →", false);
            }
        }

        // Score every eligible product
        Set<String> queryTokens = extractSearchTokens(q);
        String requestedCategory = detectCategoryIntent(q);
        String requestedColor = detectColorKeyword(q);
        String requestedSize = detectSizeKeyword(q);

        Map<ProductItem, Integer> scored = new LinkedHashMap<>();
        for (ProductItem p : eligible) {
            if (maxBudget != null && p.getPrice() > maxBudget) continue;
            if (minBudget != null && p.getPrice() < minBudget) continue;

            if (askMen && !askWomen && !"MEN".equalsIgnoreCase(p.getGender()) && !"MEN".equalsIgnoreCase(p.getDepartment()) && !"UNISEX".equalsIgnoreCase(p.getGender())) {
                if (!p.matchesSubcategory("Men's Fashion")) continue;
            }
            if (askWomen && !askMen && !"WOMEN".equalsIgnoreCase(p.getGender()) && !"WOMEN".equalsIgnoreCase(p.getDepartment()) && !"UNISEX".equalsIgnoreCase(p.getGender())) {
                if (!p.matchesSubcategory("Women's Fashion")) continue;
            }
            if (askNew && !p.isNewArrival()) continue;
            if (askTrending && !p.isTrending() && !p.isBestSeller()) continue;
            if (requestedCategory != null && !p.matchesSubcategory(requestedCategory)) continue;

            int score = 0;
            String hay = (safeStr(p.getName()) + " " + safeStr(p.getCategory()) + " " + safeStr(p.getSubcategory()) + " "
                + safeStr(p.getDepartment()) + " " + String.join(" ", safeList(p.getTags())) + " "
                + String.join(" ", safeList(p.getColors())) + " " + safeStr(p.getDescription()) + " " + safeStr(p.getSpecs())).toLowerCase(Locale.ROOT);

            if (requestedCategory != null && p.matchesSubcategory(requestedCategory)) score += 30;
            if (askMen && p.matchesSubcategory("Men's Fashion")) score += 20;
            if (askWomen && p.matchesSubcategory("Women's Fashion")) score += 20;
            if (askNew && p.isNewArrival()) score += 15;
            if (askTrending && p.isTrending()) score += 15;

            if (requestedColor != null) {
                boolean hasCol = false;
                for (String c : safeList(p.getColors())) {
                    if (safeStr(c).toLowerCase(Locale.ROOT).contains(requestedColor)) { hasCol = true; break; }
                }
                if (hasCol) score += 25;
                else continue;
            }

            if (requestedSize != null) {
                boolean hasSz = false;
                for (String s : safeList(p.getSizes())) {
                    if (s != null && s.equalsIgnoreCase(requestedSize)) { hasSz = true; break; }
                }
                if (hasSz) score += 20;
                else continue;
            }

            int tokenHits = 0;
            for (String tok : queryTokens) {
                if (safeStr(p.getName()).toLowerCase(Locale.ROOT).contains(tok)) {
                    score += 18;
                    tokenHits++;
                } else if (hay.contains(tok)) {
                    score += 8;
                    tokenHits++;
                }
            }

            if (queryTokens.isEmpty() || tokenHits > 0 || requestedCategory != null || askMen || askWomen || askNew || askTrending || maxBudget != null) {
                if (p.getStockQty() > 0) score += 5;
                if (p.isTrending()) score += 3;
                scored.put(p, score);
            }
        }

        boolean sortCheapest = containsAny(q, "cheapest", "lowest price", "least expensive", "budget");
        boolean sortHighest = containsAny(q, "most expensive", "highest price", "premium");
        List<Map.Entry<ProductItem, Integer>> ranked = new ArrayList<>(scored.entrySet());
        ranked.sort((a, b) -> {
            if (sortCheapest) {
                int pCmp = Integer.compare(a.getKey().getPrice(), b.getKey().getPrice());
                if (pCmp != 0) return pCmp;
            } else if (sortHighest) {
                int pCmp = Integer.compare(b.getKey().getPrice(), a.getKey().getPrice());
                if (pCmp != 0) return pCmp;
            }
            int cmp = Integer.compare(b.getValue(), a.getValue());
            if (cmp != 0) return cmp;
            return Double.compare(b.getKey().getRating(), a.getKey().getRating());
        });

        List<ProductItem> top = new ArrayList<>();
        for (int i = 0; i < Math.min(4, ranked.size()); i++) {
            top.add(ranked.get(i).getKey());
        }

        if (top.isEmpty()) {
            // Fallback to top trending real products under ₹5,000
            List<ProductItem> fallback = new ArrayList<>();
            for (ProductItem p : eligible) {
                if (p.getStockQty() > 0 && (maxBudget == null || p.getPrice() <= maxBudget)) {
                    fallback.add(p);
                    if (fallback.size() >= 3) break;
                }
            }
            if (fallback.isEmpty() && !eligible.isEmpty()) {
                fallback = eligible.subList(0, Math.min(3, eligible.size()));
            }
            return new ChatResponse(
                "I couldn't find an exact match for \"" + q + "\" with those filters, so here are popular in-stock NEXUS LUXE styles under ₹5,000 instead. Try asking by garment type (e.g., \"kurti under ₹1,500\", \"men's sneakers\", \"watches\").",
                fallback, "SHOP", "Browse All Products →", false
            );
        }

        // If the customer asked specifically about stock/sizes/colors/description of a specific item
        if (askStockOrDetail && top.size() >= 1 && ranked.get(0).getValue() >= 26) {
            ProductItem best = top.get(0);
            return new ChatResponse(formatSingleProductAnswer(best), top, "SHOP", "Browse More →", false);
        }

        StringBuilder msg = new StringBuilder();
        if (askNew) msg.append("Here are our latest New Arrivals (all priced below ₹5,000):\n");
        else if (askMen && !askWomen) msg.append("Here are curated Men's Collection recommendations (under ₹5,000):\n");
        else if (askWomen && !askMen) msg.append("Here are curated Women's Collection recommendations (under ₹5,000):\n");
        else if (requestedCategory != null) msg.append("Top picks in ").append(requestedCategory).append(" (under ₹5,000):\n");
        else msg.append("Here are the best NEXUS LUXE matches from our live catalog (all under ₹5,000):\n");

        for (ProductItem p : top) {
            msg.append("• ").append(p.getName()).append(" — ")
               .append(ThemePalette.formatInr(p.getPrice()))
               .append(" (").append(p.getStockQty() > 0 ? p.getStockQty() + " in stock" : "Out of Stock")
               .append(" • Sizes: ").append(String.join(", ", p.getSizes())).append(")\n");
        }
        msg.append("Click \"View\" for full details or \"+ Cart\" to add straight to your bag.");

        String route = askMen && !askWomen ? "MEN" : (askWomen && !askMen ? "WOMEN" : (askNew ? "NEW_ARRIVALS" : "SHOP"));
        String label = askMen && !askWomen ? "Open Men's Collection →" : (askWomen && !askMen ? "Open Women's Collection →" : "View Full Catalog →");
        return new ChatResponse(msg.toString().trim(), top, route, label, false);
    }

    private String formatSingleProductAnswer(ProductItem p) {
        StringBuilder sizeBreakdown = new StringBuilder();
        if (p.getSizeStock() != null) {
            p.getSizeStock().forEach((sz, qty) -> {
                if (sizeBreakdown.length() > 0) sizeBreakdown.append(", ");
                sizeBreakdown.append(sz).append(": ").append(qty);
            });
        }
        String discountInfo = p.hasDiscount()
            ? " (MRP " + ThemePalette.formatInr(p.getOriginalPrice()) + " • Save " + p.getDiscountPercent() + "%)"
            : "";
        return safeStr(p.getName()) + " [" + safeStr(p.getSku()) + "]\n"
            + "• Category: " + safeStr(p.getCategory()) + " (" + safeStr(p.getDepartment()) + ")\n"
            + "• Price: " + ThemePalette.formatInr(p.getPrice()) + discountInfo + "\n"
            + "• Availability: " + safeStr(p.getStockStatusLabel()) + " (" + p.getStockQty() + " units total)\n"
            + "• Size-Wise Stock: " + (sizeBreakdown.length() > 0 ? sizeBreakdown : String.join(", ", safeList(p.getSizes()))) + "\n"
            + "• Available Colors: " + String.join(", ", safeList(p.getColors())) + "\n"
            + "• Description: " + safeStr(p.getDescription());
    }

    // =========================================================================
    // EXTERNAL AI API INTEGRATION (GEMINI / OPENAI) VIA ENV VARS
    // =========================================================================
    private String callGeminiWithGrounding(String apiKey, String username, String userQuery, ChatResponse grounded) {
        try {
            String prompt = buildSystemAndGroundingPrompt(username, userQuery, grounded);
            String body = "{\"contents\":[{\"parts\":[{\"text\":" + jsonQuote(prompt) + "}]}],"
                + "\"generationConfig\":{\"temperature\":0.35,\"maxOutputTokens\":380}}";

            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

            HttpClient client = httpClientOrNull();
            if (client == null) return null;
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return extractJsonTextField(resp.body());
            }
        } catch (Throwable ignored) {
            // Graceful fallback to live DB-grounded local response
        }
        return null;
    }

    private String callOpenAiWithGrounding(String apiKey, String username, String userQuery, ChatResponse grounded) {
        try {
            String prompt = buildSystemAndGroundingPrompt(username, userQuery, grounded);
            String body = "{\"model\":\"gpt-4o-mini\",\"temperature\":0.35,\"max_tokens\":380,"
                + "\"messages\":[{\"role\":\"user\",\"content\":" + jsonQuote(prompt) + "}]}";

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

            HttpClient client = httpClientOrNull();
            if (client == null) return null;
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return extractOpenAiContent(resp.body());
            }
        } catch (Throwable ignored) {
            // Graceful fallback
        }
        return null;
    }

    private String buildSystemAndGroundingPrompt(String username, String userQuery, ChatResponse grounded) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are the NEXUS LUXE Atelier AI Fashion Stylist. Answer warmly, concisely, and helpfully.\n")
          .append("STRICT RULES:\n")
          .append("1. ONLY cite products, SKUs, prices, sizes, colors, stock counts, coupons, and orders from the LIVE DATA below.\n")
          .append("2. NEVER invent or hallucinate product details or prices. All prices must be in INR (₹) and below ₹5,000.\n")
          .append("3. If recommending products from the list below, end your reply with a single line: SKUS: SKU1, SKU2\n\n")
          .append("LIVE MATCHING PRODUCTS:\n");

        for (ProductItem p : grounded.getProducts()) {
            sb.append("- ").append(p.getSku()).append(" | ").append(p.getName())
              .append(" | ").append(p.getCategory()).append(" (").append(p.getDepartment()).append(")")
              .append(" | Price: ").append(ThemePalette.formatInr(p.getPrice()))
              .append(" | Stock: ").append(p.getStockQty())
              .append(" | Sizes: ").append(String.join("/", p.getSizes()))
              .append(" | Colors: ").append(String.join("/", p.getColors()))
              .append(" | ").append(p.getDescription()).append("\n");
        }

        sb.append("\nLIVE CART (@").append(username).append("): ")
          .append(store.getCartCount(username)).append(" items, Subtotal ")
          .append(ThemePalette.formatInr(store.getCartSubtotal(username))).append("\n");

        sb.append("ACTIVE COUPONS: ");
        for (CouponRecord c : store.getCoupons()) {
            if (c.isActive() && !c.isExpired()) {
                sb.append(c.getCode()).append(" (").append(c.getDiscountType()).append(" ")
                  .append(c.getDiscountValue()).append(", min ").append(ThemePalette.formatInr(c.getMinPurchaseAmount())).append("); ");
            }
        }
        sb.append("\nGROUNDED SUMMARY:\n").append(grounded.getReplyText()).append("\n\n");
        sb.append("CUSTOMER QUESTION: ").append(userQuery);
        return sb.toString();
    }

    private List<ProductItem> extractReferencedOrKeep(String aiText, List<ProductItem> defaults) {
        Matcher m = Pattern.compile("SKUS:\\s*(.+)", Pattern.CASE_INSENSITIVE).matcher(aiText);
        if (m.find()) {
            List<ProductItem> found = new ArrayList<>();
            for (String token : m.group(1).split("[,\\s]+")) {
                ProductItem item = store.findBySku(token.trim());
                if (item != null && item.isActive() && item.getPrice() < MAX_CATALOG_PRICE_INR && !found.contains(item)) {
                    found.add(item);
                }
            }
            if (!found.isEmpty()) return found.subList(0, Math.min(4, found.size()));
        }
        return defaults;
    }

    private String stripSkuFooter(String aiText) {
        return aiText.replaceAll("(?im)^\\s*SKUS:.*$", "").trim();
    }

    // =========================================================================
    // PARSING & UTILITY HELPERS
    // =========================================================================
    private static String firstNonBlankEnv(String... names) {
        for (String n : names) {
            String v = System.getenv(n);
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return null;
    }

    private static boolean containsAny(String haystack, String... needles) {
        for (String n : needles) {
            if (haystack.contains(n)) return true;
        }
        return false;
    }

    private static Integer extractMaxBudget(String q) {
        Matcher m = Pattern.compile("(?:under|below|less than|upto|up to|max|within|<)\\s*(?:₹|rs\\.?|inr)?\\s*([\\d,]+)").matcher(q);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1).replace(",", "")); } catch (NumberFormatException ignored) {}
        }
        Matcher between = Pattern.compile("between\\s*(?:₹|rs\\.?|inr)?\\s*[\\d,]+\\s*(?:and|to|-)\\s*(?:₹|rs\\.?|inr)?\\s*([\\d,]+)").matcher(q);
        if (between.find()) {
            try { return Integer.parseInt(between.group(1).replace(",", "")); } catch (NumberFormatException ignored) {}
        }
        if (containsAny(q, "cheap", "budget", "affordable")) return 1500;
        return null;
    }

    private static Integer extractMinBudget(String q) {
        Matcher m = Pattern.compile("(?:above|over|more than|min|from|>=?)\\s*(?:₹|rs\\.?|inr)?\\s*([\\d,]+)").matcher(q);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1).replace(",", "")); } catch (NumberFormatException ignored) {}
        }
        Matcher between = Pattern.compile("between\\s*(?:₹|rs\\.?|inr)?\\s*([\\d,]+)\\s*(?:and|to|-)").matcher(q);
        if (between.find()) {
            try { return Integer.parseInt(between.group(1).replace(",", "")); } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private static String detectCategoryIntent(String q) {
        if (containsAny(q, "traditional", "saree", "lehenga", "sherwani", "ethnic", "festive", "bridal")) return "Traditional Wear";
        if (containsAny(q, "kurti", "anarkali", "dress", "gown", "jumpsuit", "midi", "maxi")) return "Dresses & Kurtis";
        if (containsAny(q, "t-shirt", "tshirt", "tee", "polo", "shirt", "blouse")) return "Shirts & T-Shirts";
        if (containsAny(q, "jean", "denim", "trouser", "chino", "pant", "palazzo")) return "Jeans & Trousers";
        if (containsAny(q, "jacket", "hoodie", "blazer", "coat", "sweater", "bomber")) return "Jackets & Hoodies";
        if (containsAny(q, "shoe", "sneaker", "heel", "boot", "sandal", "loafer", "oxford", "footwear", "pump", "trainer")) return "Shoes & Sneakers";
        if (containsAny(q, "handbag", "bag", "tote", "crossbody", "satchel", "clutch")) return "Handbags";
        if (containsAny(q, "watch", "chronograph", "timepiece")) return "Watches";
        if (containsAny(q, "sunglass", "eyewear", "aviator")) return "Sunglasses";
        if (containsAny(q, "jewelry", "jewellery", "necklace", "earring", "bracelet", "pearl", "scarf", "belt", "perfume", "parfum", "fragrance", "accessories")) return "Fashion Accessories";
        return null;
    }

    private static String detectColorKeyword(String q) {
        String[] cols = {"burgundy", "ivory", "charcoal", "black", "rose", "navy", "emerald", "camel", "gold", "indigo", "sage", "chocolate", "crimson"};
        for (String c : cols) {
            if (Pattern.compile("\\b" + c + "\\b").matcher(q).find()) {
                return "black".equals(c) ? "charcoal" : c;
            }
        }
        return null;
    }

    private static String detectSizeKeyword(String q) {
        Matcher uk = Pattern.compile("\\b(uk\\s*[5-9]|uk\\s*10)\\b").matcher(q);
        if (uk.find()) return uk.group(1).toUpperCase(Locale.ROOT).replaceAll("\\s+", " ");
        Matcher std = Pattern.compile("\\bsize\\s+(xs|s|m|l|xl)\\b").matcher(q);
        if (std.find()) return std.group(1).toUpperCase(Locale.ROOT);
        return null;
    }

    private static Set<String> extractSearchTokens(String q) {
        Set<String> stop = new LinkedHashSet<>(Arrays.asList(
            "show", "me", "find", "recommend", "suggest", "give", "want", "looking", "for", "a", "an", "the",
            "please", "can", "you", "have", "any", "do", "is", "are", "in", "on", "with", "under", "below",
            "above", "over", "between", "and", "or", "of", "to", "collection", "collections", "product", "products",
            "item", "items", "stock", "available", "availability", "price", "prices", "size", "sizes", "color",
            "colors", "colour", "colours", "describe", "details", "detail", "what", "which", "best", "good",
            "men", "mens", "men's", "women", "womens", "women's", "fashion", "wear", "new", "arrival", "arrivals",
            "trending", "inr", "rs", "rupees"
        ));
        Set<String> tokens = new LinkedHashSet<>();
        for (String w : q.replaceAll("[^a-z0-9\\s-]", " ").split("\\s+")) {
            if (w.length() >= 3 && !stop.contains(w) && !w.matches("\\d+")) {
                tokens.add(w);
            }
        }
        return tokens;
    }

    private static String jsonQuote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(ch);
            }
        }
        return sb.append("\"").toString();
    }

    private static String extractJsonTextField(String json) {
        Matcher m = Pattern.compile("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (m.find()) return unescapeJson(m.group(1));
        return null;
    }

    private static String extractOpenAiContent(String json) {
        Matcher m = Pattern.compile("\"content\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (m.find()) return unescapeJson(m.group(1));
        return null;
    }

    private static String unescapeJson(String s) {
        return s.replace("\\n", "\n")
                .replace("\\r", "")
                .replace("\\t", "  ")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private static String sanitizeUsername(String username) {
        if (username == null || username.isBlank()) return "Guest";
        String trimmed = username.trim();
        int at = trimmed.indexOf('@');
        return at > 0 ? trimmed.substring(0, at) : trimmed;
    }

    private static String safeStr(String s) {
        return s == null ? "" : s;
    }

    private static List<String> safeList(List<String> list) {
        return list == null ? List.of() : list;
    }
}
