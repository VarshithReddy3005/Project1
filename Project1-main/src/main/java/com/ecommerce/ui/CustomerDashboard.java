package com.ecommerce.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import com.ecommerce.model.User;
import com.ecommerce.ui.customer.FashionChatbotOverlay;
import com.ecommerce.ui.customer.StorefrontWidgets;
import com.ecommerce.ui.customer.UiMockStore;
import com.ecommerce.ui.customer.UiMockStore.CartLine;
import com.ecommerce.ui.customer.UiMockStore.OrderLinePreview;
import com.ecommerce.ui.customer.UiMockStore.OrderPreview;
import com.ecommerce.ui.customer.UiMockStore.ProductItem;
import com.ecommerce.ui.theme.ProductArtworkPanel;
import com.ecommerce.ui.theme.ThemePalette;
import com.ecommerce.ui.theme.UiComponents;
import com.ecommerce.ui.theme.UiComponents.ModernField;
import com.ecommerce.ui.theme.UiComponents.PrimaryButton;
import com.ecommerce.ui.theme.UiComponents.RoundedPanel;
import com.ecommerce.ui.theme.UiComponents.SecondaryButton;
import com.ecommerce.ui.theme.UiComponents.StatusToastBanner;
import com.ecommerce.ui.theme.UiComponents.ViewportWidthPanel;
import com.ecommerce.ui.theme.UiComponents.WrapLayout;

/**
 * NEXUS LUXE • Fashion & Lifestyle Customer Storefront.
 * Warm Ivory (#F8F3ED) & Deep Burgundy (#702D42) editorial shopping experience across
 * Home, Women, Men, Footwear, Accessories, New Arrivals, Trending, Details, Cart, Wishlist, Checkout & Profile.
 */
public class CustomerDashboard extends JFrame {

    private final User user;
    private final UiMockStore store = UiMockStore.getInstance();

    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageHost = new JPanel(pageLayout);
    private String currentPage = "HOME";
    private final Map<String, SidebarNavButton> sidebarButtons = new LinkedHashMap<>();

    // Fixed Left Sidebar & Top Header Bar Controls
    private JPanel sidebarShell;
    private boolean mobileSidebarOpen = false;
    private final JLabel brandLabel = new JLabel("NEXUS LUXE");
    private final JLabel activePageTitle = new JLabel("Welcome to NEXUS LUXE");
    private final JLabel activePageSubtitle = new JLabel("Discover curated fashion under ₹5,000 across Women's, Men's, Footwear & Accessories");
    private SecondaryButton mobileMenuBtn;
    private ModernField topSearchField;
    private StatusToastBanner globalToast;
    private Timer toastHideTimer;

    private static final String[][] SIDEBAR_ITEMS = {
        {"HOME",       "Home",               "HOME"},
        {"SHOP",       "Shop Products",      "SHOP"},
        {"CATEGORIES", "Categories",         "CATEGORIES"},
        {"CART",       "My Cart",            "CART"},
        {"WISHLIST",   "My Wishlist",        "WISHLIST"},
        {"ORDERS",     "My Orders",          "ORDERS"},
        {"PROFILE",    "My Profile",         "PROFILE"},
        {"OFFERS",     "Offers & Discounts", "OFFERS"},
        {"CONTACT",    "Contact Us",         "CONTACT"}
    };

    // Collection & Filter State
    private String activeDepartment = "ALL"; // ALL, WOMEN, MEN, FOOTWEAR, ACCESSORIES
    private String selectedSubcategory = "All";
    private String homeCategoryFilter = "All Products";
    private String searchQuery = "";
    private String sizeFilter = "ALL";
    private String priceRangeFilter = "ALL";
    private String sortOption = "FEATURED";
    private boolean newArrivalsOnly = false;
    private boolean trendingOnly = false;
    private boolean saleOnly = false;
    private String prefilledCouponCode = "";

    // Active Details & Order State
    private ProductItem selectedProduct;
    private OrderPreview lastPlacedOrder;
    private FashionChatbotOverlay chatbotOverlay;

    // Page Content Containers
    private final JPanel homePageContent = new JPanel();
    private final JPanel collectionPageContent = new JPanel();
    private final JPanel categoriesPageContent = new JPanel();
    private final JPanel detailsPageContent = new JPanel();
    private final JPanel cartPageContent = new JPanel();
    private final JPanel checkoutPageContent = new JPanel();
    private final JPanel orderSuccessContent = new JPanel();
    private final JPanel ordersPageContent = new JPanel();
    private final JPanel wishlistPageContent = new JPanel();
    private final JPanel profilePageContent = new JPanel();
    private final JPanel offersPageContent = new JPanel();
    private final JPanel contactPageContent = new JPanel();

    public CustomerDashboard(User user) {
        this.user = user;

        setTitle("NEXUS LUXE • Fashion Storefront (" + user.getDisplayUsername() + ")");
        setSize(1340, 840);
        setMinimumSize(new Dimension(820, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(ThemePalette.BG_IVORY);
        setContentPane(root);

        // Fixed Left-Side Navigation Sidebar (Admin Dashboard Inspired)
        sidebarShell = buildSidebar();
        root.add(sidebarShell, BorderLayout.WEST);

        // Right Main Workspace (Sticky Header + Toast + Scrollable Storefront Pages)
        JPanel mainArea = new JPanel(new BorderLayout(0, 12));
        mainArea.setBackground(ThemePalette.BG_IVORY);
        mainArea.setBorder(new EmptyBorder(14, 20, 18, 22));

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(buildHeaderBar(), BorderLayout.NORTH);

        globalToast = new StatusToastBanner();
        globalToast.setPreferredSize(new Dimension(600, 34));
        north.add(globalToast, BorderLayout.SOUTH);
        mainArea.add(north, BorderLayout.NORTH);

        pageHost.setOpaque(false);
        pageHost.add(wrapInScrollPane(homePageContent), "HOME");
        pageHost.add(wrapInScrollPane(collectionPageContent), "COLLECTION");
        pageHost.add(wrapInScrollPane(categoriesPageContent), "CATEGORIES");
        pageHost.add(wrapInScrollPane(detailsPageContent), "DETAILS");
        pageHost.add(wrapInScrollPane(cartPageContent), "CART");
        pageHost.add(wrapInScrollPane(checkoutPageContent), "CHECKOUT");
        pageHost.add(wrapInScrollPane(orderSuccessContent), "ORDER_SUCCESS");
        pageHost.add(wrapInScrollPane(ordersPageContent), "ORDERS");
        pageHost.add(wrapInScrollPane(wishlistPageContent), "WISHLIST");
        pageHost.add(wrapInScrollPane(profilePageContent), "PROFILE");
        pageHost.add(wrapInScrollPane(offersPageContent), "OFFERS");
        pageHost.add(wrapInScrollPane(contactPageContent), "CONTACT");
        mainArea.add(pageHost, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);

        // Floating AI Fashion Shopping Assistant at bottom-right
        chatbotOverlay = new FashionChatbotOverlay(user.getUsername(), new FashionChatbotOverlay.ChatbotHostActions() {
            @Override
            public void onViewProduct(ProductItem product) {
                selectedProduct = product;
                navigateTo("DETAILS");
            }

            @Override
            public void onAddToCart(ProductItem product) {
                store.addToCart(user.getUsername(), product, 1);
                refreshNavBadges();
                showToast("Added \"" + product.getName() + "\" to your shopping bag.", StatusToastBanner.Type.SUCCESS);
            }

            @Override
            public void onNavigate(String route) {
                handleNavAction(route);
            }
        });
        JLayeredPane layered = getLayeredPane();
        layered.add(chatbotOverlay.getTriggerButton(), JLayeredPane.PALETTE_LAYER);
        layered.add(chatbotOverlay.getChatWindow(), JLayeredPane.POPUP_LAYER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveSidebarVisibility();
                repositionChatbot();
            }
        });
        getLayeredPane().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                repositionChatbot();
            }
        });

        refreshNavBadges();
        navigateTo("HOME");
        SwingUtilities.invokeLater(this::repositionChatbot);
    }

    public FashionChatbotOverlay getChatbotOverlay() {
        return chatbotOverlay;
    }

    private void repositionChatbot() {
        if (chatbotOverlay == null) return;
        int w = getLayeredPane().getWidth();
        int h = getLayeredPane().getHeight();
        if (w <= 0) w = getContentPane().getWidth();
        if (h <= 0) h = getContentPane().getHeight();
        if (w <= 0) w = getWidth() - 16;
        if (h <= 0) h = getHeight() - 38;
        chatbotOverlay.reposition(w, h);
    }

    private void updateResponsiveSidebarVisibility() {
        boolean compact = getWidth() < 1040;
        mobileMenuBtn.setVisible(compact);
        if (!compact) {
            mobileSidebarOpen = false;
            sidebarShell.setVisible(true);
        } else {
            sidebarShell.setVisible(mobileSidebarOpen);
        }
        sidebarShell.revalidate();
        getContentPane().revalidate();
    }

    private JScrollPane wrapInScrollPane(JPanel content) {
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(4, 4, 24, 8));

        ViewportWidthPanel alignTop = new ViewportWidthPanel();
        alignTop.setLayout(new BorderLayout());
        alignTop.setBackground(ThemePalette.BG_IVORY);
        alignTop.add(content, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(alignTop);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        UiComponents.styleScrollPane(sp);
        return sp;
    }

    // =========================================================================
    // FIXED LEFT-SIDE NAVIGATION SIDEBAR & TOP HEADER BAR
    // =========================================================================
    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout(0, 14));
        side.setBackground(ThemePalette.BG_CREAM);
        side.setPreferredSize(new Dimension(238, 800));
        side.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, ThemePalette.BORDER_BEIGE),
            new EmptyBorder(20, 14, 18, 14)
        ));

        // Brand Identity Block (Clickable to Home)
        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(new EmptyBorder(0, 8, 10, 8));
        brandBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        brandBox.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleNavAction("HOME"); }
        });

        brandLabel.setFont(ThemePalette.FONT_BRAND);
        brandLabel.setForeground(ThemePalette.ACCENT_BURGUNDY);
        brandLabel.setAlignmentX(0f);
        brandBox.add(brandLabel);

        JLabel clientSub = new JLabel("ATELIER CLIENT BOUTIQUE");
        clientSub.setFont(ThemePalette.FONT_BADGE);
        clientSub.setForeground(ThemePalette.TEXT_MUTED);
        clientSub.setAlignmentX(0f);
        brandBox.add(Box.createVerticalStrut(3));
        brandBox.add(clientSub);
        side.add(brandBox, BorderLayout.NORTH);

        // Scroll-safe Navigation Items List
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        for (String[] item : SIDEBAR_ITEMS) {
            SidebarNavButton btn = new SidebarNavButton(item[2], item[1]);
            final String key = item[0];
            btn.addActionListener(e -> {
                if (getWidth() < 1040) {
                    mobileSidebarOpen = false;
                    sidebarShell.setVisible(false);
                }
                handleNavAction(key);
            });
            sidebarButtons.put(key, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(4));
        }

        JScrollPane navScroll = new JScrollPane(navList);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));
        side.add(navScroll, BorderLayout.CENTER);

        // Bottom Pinned Signed-In User & Logout Button
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        JLabel userTag = new JLabel("Signed in: " + user.getDisplayUsername());
        userTag.setFont(ThemePalette.FONT_SMALL);
        userTag.setForeground(ThemePalette.TEXT_MUTED);
        userTag.setBorder(new EmptyBorder(4, 8, 0, 8));
        bottom.add(userTag, BorderLayout.NORTH);

        SidebarNavButton logoutBtn = new SidebarNavButton("LOGOUT", "Logout");
        logoutBtn.setDangerStyle(true);
        logoutBtn.addActionListener(e -> performLogout());
        bottom.add(logoutBtn, BorderLayout.SOUTH);
        side.add(bottom, BorderLayout.SOUTH);

        return side;
    }

    private JPanel buildHeaderBar() {
        RoundedPanel header = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        header.setLayout(new BorderLayout(16, 0));
        header.setBorder(new EmptyBorder(10, 18, 10, 18));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        mobileMenuBtn = new SecondaryButton("Menu", ThemePalette.BORDER_BEIGE);
        mobileMenuBtn.setVisible(false);
        mobileMenuBtn.setBorder(new EmptyBorder(7, 11, 7, 11));
        mobileMenuBtn.addActionListener(e -> handleMobileMenuAction());
        left.add(mobileMenuBtn);

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        activePageTitle.setFont(ThemePalette.FONT_H2);
        activePageTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        activePageSubtitle.setFont(ThemePalette.FONT_SMALL);
        activePageSubtitle.setForeground(ThemePalette.TEXT_MUTED);
        titleCol.add(activePageTitle);
        titleCol.add(activePageSubtitle);
        left.add(titleCol);
        header.add(left, BorderLayout.WEST);

        // Premium Search Bar
        JPanel searchWrap = new JPanel(new BorderLayout(8, 0));
        searchWrap.setOpaque(false);
        searchWrap.setMinimumSize(new Dimension(170, 38));
        topSearchField = new ModernField("Search dresses, kurtis, shirts, watches, shoes...", ModernField.IconType.SEARCH);
        topSearchField.setPreferredSize(new Dimension(210, 38));
        topSearchField.setMinimumSize(new Dimension(130, 38));
        topSearchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    executeTopSearch();
                }
            }
        });
        SecondaryButton searchBtn = new SecondaryButton("Search", ThemePalette.ACCENT_BURGUNDY);
        searchBtn.setBorder(new EmptyBorder(7, 12, 7, 12));
        searchBtn.addActionListener(e -> executeTopSearch());
        searchWrap.add(topSearchField, BorderLayout.CENTER);
        searchWrap.add(searchBtn, BorderLayout.EAST);
        header.add(searchWrap, BorderLayout.CENTER);

        // Account Menu & Sign Out (Wishlist/Cart moved to sidebar)
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        SecondaryButton profileBtn = new SecondaryButton(user.getDisplayUsername(), ThemePalette.BORDER_BEIGE);
        profileBtn.setBorder(new EmptyBorder(7, 11, 7, 11));
        profileBtn.addActionListener(e -> showAccountMenu(profileBtn));
        right.add(profileBtn);

        // Sign Out button (matching Admin Dashboard design)
        SecondaryButton signOutBtn = new SecondaryButton("Sign Out", ThemePalette.ACCENT_ROSE);
        signOutBtn.setForeground(ThemePalette.ACCENT_BURGUNDY);
        signOutBtn.setBorder(new EmptyBorder(7, 11, 7, 11));
        signOutBtn.addActionListener(e -> performLogout());
        right.add(signOutBtn);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void executeTopSearch() {
        searchQuery = topSearchField.getText().trim();
        activeDepartment = "ALL";
        selectedSubcategory = "All";
        newArrivalsOnly = false;
        trendingOnly = false;
        navigateTo("COLLECTION");
    }

    private void handleMobileMenuAction() {
        if (getWidth() >= 760) {
            mobileSidebarOpen = !mobileSidebarOpen;
            sidebarShell.setVisible(mobileSidebarOpen);
            getContentPane().revalidate();
            getContentPane().repaint();
        } else {
            showMobileNavMenu();
        }
    }

    private void showMobileNavMenu() {
        JPopupMenu menu = new JPopupMenu();
        for (String[] item : SIDEBAR_ITEMS) {
            JMenuItem mi = new JMenuItem(item[1]);
            mi.addActionListener(e -> handleNavAction(item[0]));
            menu.add(mi);
        }
        menu.addSeparator();
        JMenuItem out = new JMenuItem("Logout");
        out.addActionListener(e -> performLogout());
        menu.add(out);
        menu.show(mobileMenuBtn, 0, mobileMenuBtn.getHeight() + 4);
    }

    private void showAccountMenu(SecondaryButton anchor) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem prof = new JMenuItem("My Profile");
        prof.addActionListener(e -> navigateTo("PROFILE"));
        menu.add(prof);

        JMenuItem ord = new JMenuItem("My Orders & Tracking");
        ord.addActionListener(e -> navigateTo("ORDERS"));
        menu.add(ord);

        JMenuItem wish = new JMenuItem("My Wishlist");
        wish.addActionListener(e -> navigateTo("WISHLIST"));
        menu.add(wish);

        JMenuItem off = new JMenuItem("Offers & Discounts");
        off.addActionListener(e -> navigateTo("OFFERS"));
        menu.add(off);

        menu.addSeparator();
        JMenuItem out = new JMenuItem("Logout");
        out.addActionListener(e -> performLogout());
        menu.add(out);
        menu.show(anchor, 0, anchor.getHeight() + 4);
    }

    private void performLogout() {
        new LoginFrame().setVisible(true);
        dispose();
    }

    private void handleNavAction(String target) {
        searchQuery = "";
        topSearchField.setText("");
        sizeFilter = "ALL";
        priceRangeFilter = "ALL";
        sortOption = "FEATURED";
        saleOnly = false;

        switch (target) {
            case "WOMEN":
            case "MEN":
            case "FOOTWEAR":
            case "ACCESSORIES":
                activeDepartment = target;
                selectedSubcategory = "All";
                newArrivalsOnly = false;
                trendingOnly = false;
                navigateTo(target);
                break;
            case "NEW_ARRIVALS":
                activeDepartment = "ALL";
                selectedSubcategory = "All";
                newArrivalsOnly = true;
                trendingOnly = false;
                navigateTo("NEW_ARRIVALS");
                break;
            case "TRENDING":
                activeDepartment = "ALL";
                selectedSubcategory = "All";
                newArrivalsOnly = false;
                trendingOnly = true;
                navigateTo("TRENDING");
                break;
            case "SHOP":
                activeDepartment = "ALL";
                selectedSubcategory = "All";
                newArrivalsOnly = false;
                trendingOnly = false;
                navigateTo("COLLECTION");
                break;
            case "HOME":
                activeDepartment = "ALL";
                selectedSubcategory = "All";
                homeCategoryFilter = "All Products";
                newArrivalsOnly = false;
                trendingOnly = false;
                navigateTo("HOME");
                break;
            default:
                navigateTo(target);
        }
    }

    public void showPage(String route) {
        handleNavAction(route);
    }

    public void showProductDetails(ProductItem product) {
        this.selectedProduct = product;
        navigateTo("DETAILS");
    }

    private void navigateTo(String route) {
        currentPage = route;

        String sidebarKey = route;
        if ("COLLECTION".equals(route) || "WOMEN".equals(route) || "MEN".equals(route)
            || "FOOTWEAR".equals(route) || "ACCESSORIES".equals(route)
            || "NEW_ARRIVALS".equals(route) || "TRENDING".equals(route) || "DETAILS".equals(route)) {
            sidebarKey = "SHOP";
        } else if ("CHECKOUT".equals(route) || "ORDER_SUCCESS".equals(route)) {
            sidebarKey = "CART";
        }
        for (Map.Entry<String, SidebarNavButton> entry : sidebarButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(sidebarKey));
        }

        switch (route) {
            case "HOME":
                activePageTitle.setText("Welcome back, " + user.getDisplayUsername());
                activePageSubtitle.setText("Curated fashion under ₹5,000");
                renderHomePage();
                pageLayout.show(pageHost, "HOME");
                break;
            case "WOMEN":
            case "MEN":
            case "FOOTWEAR":
            case "ACCESSORIES":
            case "NEW_ARRIVALS":
            case "TRENDING":
            case "COLLECTION":
                activePageTitle.setText("Shop Products");
                activePageSubtitle.setText("Browse all 87 fashion styles under ₹5,000 with category, size & price filters");
                renderCollectionPage();
                pageLayout.show(pageHost, "COLLECTION");
                break;
            case "CATEGORIES":
                activePageTitle.setText("Fashion Categories");
                activePageSubtitle.setText("Explore 12 curated apparel, footwear, accessories & traditional collections");
                renderCategoriesPage();
                pageLayout.show(pageHost, "CATEGORIES");
                break;
            case "DETAILS":
                activePageTitle.setText("Product Details");
                activePageSubtitle.setText(selectedProduct != null ? selectedProduct.getName() : "Atelier garment specification");
                renderDetailsPage();
                pageLayout.show(pageHost, "DETAILS");
                break;
            case "CART":
                activePageTitle.setText("My Shopping Cart");
                activePageSubtitle.setText("Review selected sizes, colors, quantities & seasonal savings");
                renderCartPage();
                pageLayout.show(pageHost, "CART");
                break;
            case "CHECKOUT":
                activePageTitle.setText("Checkout & Delivery");
                activePageSubtitle.setText("Apply promo coupons and confirm your shipping details");
                renderCheckoutPage();
                pageLayout.show(pageHost, "CHECKOUT");
                break;
            case "ORDER_SUCCESS":
                activePageTitle.setText("Order Confirmed");
                activePageSubtitle.setText("Thank you for shopping with NEXUS LUXE");
                renderOrderSuccessPage();
                pageLayout.show(pageHost, "ORDER_SUCCESS");
                break;
            case "ORDERS":
                activePageTitle.setText("My Orders & Tracking");
                activePageSubtitle.setText("Track active shipments, order items & past boutique invoices");
                renderOrdersPage();
                pageLayout.show(pageHost, "ORDERS");
                break;
            case "WISHLIST":
                activePageTitle.setText("My Wishlist");
                activePageSubtitle.setText("Your saved fashion pieces ready to add to cart anytime");
                renderWishlistPage();
                pageLayout.show(pageHost, "WISHLIST");
                break;
            case "PROFILE":
                activePageTitle.setText("My Profile");
                activePageSubtitle.setText("Account details, membership tier & quick order links");
                renderProfilePage();
                pageLayout.show(pageHost, "PROFILE");
                break;
            case "OFFERS":
                activePageTitle.setText("Offers & Discounts");
                activePageSubtitle.setText("Active promotional coupons & seasonal markdowns all under ₹5,000");
                renderOffersPage();
                pageLayout.show(pageHost, "OFFERS");
                break;
            case "CONTACT":
                activePageTitle.setText("Contact Us & Concierge");
                activePageSubtitle.setText("Connect with the NEXUS LUXE fashion concierge & styling desk");
                renderContactPage();
                pageLayout.show(pageHost, "CONTACT");
                break;
            default:
                activePageTitle.setText("Welcome back, " + user.getDisplayUsername());
                activePageSubtitle.setText("Curated fashion under ₹5,000");
                renderHomePage();
                pageLayout.show(pageHost, "HOME");
        }
        pageHost.revalidate();
        pageHost.repaint();
        scrollActiveToTop();
    }

    private void scrollActiveToTop() {
        SwingUtilities.invokeLater(() -> {
            for (java.awt.Component c : pageHost.getComponents()) {
                if (c.isVisible() && c instanceof JScrollPane) {
                    ((JScrollPane) c).getVerticalScrollBar().setValue(0);
                }
            }
        });
    }

    private void refreshNavBadges() {
        int cartQty = store.getCartCount(user.getUsername());
        int wishQty = store.getWishlistSkus(user.getUsername()).size();
        SidebarNavButton cartSide = sidebarButtons.get("CART");
        if (cartSide != null) cartSide.setText(cartQty > 0 ? "My Cart (" + cartQty + ")" : "My Cart");
        SidebarNavButton wishSide = sidebarButtons.get("WISHLIST");
        if (wishSide != null) wishSide.setText(wishQty > 0 ? "My Wishlist (" + wishQty + ")" : "My Wishlist");
    }

    private void showToast(String msg, StatusToastBanner.Type type) {
        globalToast.showMessage(msg, type);
        if (toastHideTimer != null && toastHideTimer.isRunning()) {
            toastHideTimer.stop();
        }
        toastHideTimer = new Timer(3500, e -> globalToast.clear());
        toastHideTimer.setRepeats(false);
        toastHideTimer.start();
    }

    private StorefrontWidgets.ProductCardListener cardListener() {
        return new StorefrontWidgets.ProductCardListener() {
            @Override
            public void onViewDetails(ProductItem product) {
                selectedProduct = product;
                navigateTo("DETAILS");
            }

            @Override
            public void onAddToCart(ProductItem product) {
                store.addToCart(user.getUsername(), product, 1);
                refreshNavBadges();
                showToast("Added \"" + product.getName() + "\" to your shopping bag.", StatusToastBanner.Type.SUCCESS);
            }

            @Override
            public void onToggleWishlist(ProductItem product) {
                boolean added = store.toggleWishlist(user.getUsername(), product.getSku());
                refreshNavBadges();
                showToast(added
                    ? "Saved \"" + product.getName() + "\" to your wishlist."
                    : "Removed \"" + product.getName() + "\" from wishlist.",
                    StatusToastBanner.Type.INFO);
                navigateTo(currentPage);
            }
        };
    }

    // =========================================================================
    // 1. FASHION HOMEPAGE
    // =========================================================================
    private void renderHomePage() {
        homePageContent.removeAll();

        // Hero Editorial Banner
        RoundedPanel hero = new RoundedPanel(20, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        hero.setLayout(new BorderLayout(24, 0));
        hero.setAlignmentX(0f);
        hero.setBorder(new EmptyBorder(28, 32, 28, 32));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        JLabel seasonTag = StorefrontWidgets.createTagLabel("WELCOME, " + user.getDisplayUsername().toUpperCase() + "  •  AUTUMN / WINTER EDIT 2026", ThemePalette.ACCENT_ROSE, ThemePalette.TEXT_CHARCOAL);
        seasonTag.setAlignmentX(0f);
        heroLeft.add(seasonTag);
        heroLeft.add(Box.createVerticalStrut(14));

        JLabel headline = new JLabel("<html><body style='width:420px;'>Discover Your Style.<br/>Define Your Identity.</body></html>");
        headline.setFont(ThemePalette.FONT_HERO);
        headline.setForeground(ThemePalette.TEXT_CHARCOAL);
        headline.setAlignmentX(0f);
        heroLeft.add(headline);
        heroLeft.add(Box.createVerticalStrut(10));

        JLabel sub = new JLabel("<html><body style='width:420px;'>Explore curated Women's &amp; Men's Couture, handcrafted footwear, and signature accessories — every style priced below ₹5,000.</body></html>");
        sub.setFont(ThemePalette.FONT_BODY);
        sub.setForeground(ThemePalette.TEXT_MUTED);
        sub.setAlignmentX(0f);
        heroLeft.add(sub);
        heroLeft.add(Box.createVerticalStrut(20));

        JPanel heroBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        heroBtns.setOpaque(false);
        heroBtns.setAlignmentX(0f);

        PrimaryButton shopWomenBtn = new PrimaryButton("Shop Women's");
        shopWomenBtn.addActionListener(e -> handleNavAction("WOMEN"));
        heroBtns.add(shopWomenBtn);

        SecondaryButton shopMenBtn = new SecondaryButton("Shop Men's", ThemePalette.ACCENT_BURGUNDY);
        shopMenBtn.setBorder(new EmptyBorder(10, 18, 10, 18));
        shopMenBtn.addActionListener(e -> handleNavAction("MEN"));
        heroBtns.add(shopMenBtn);

        SecondaryButton offersBtn = new SecondaryButton("Offers & Deals", ThemePalette.BORDER_BEIGE);
        offersBtn.setBorder(new EmptyBorder(10, 16, 10, 16));
        offersBtn.addActionListener(e -> handleNavAction("OFFERS"));
        heroBtns.add(offersBtn);

        heroLeft.add(heroBtns);
        hero.add(heroLeft, BorderLayout.CENTER);

        List<ProductItem> allProducts = store.getSampleProducts();
        JPanel heroMediaWrap = new JPanel(new BorderLayout());
        heroMediaWrap.setOpaque(false);
        heroMediaWrap.setPreferredSize(new Dimension(370, 236));
        heroMediaWrap.setCursor(new Cursor(Cursor.HAND_CURSOR));

        ProductArtworkPanel heroPhoto = ProductArtworkPanel.forBanner("/images/banners/hero_seasonal.jpg", 16, false);
        heroPhoto.setLayout(new BorderLayout());
        heroPhoto.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel lookPillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        lookPillWrap.setOpaque(false);
        lookPillWrap.add(StorefrontWidgets.createTagLabel("SEASONAL COUTURE LOOKBOOK", ThemePalette.CARD_WHITE, ThemePalette.ACCENT_BURGUNDY));
        heroPhoto.add(lookPillWrap, BorderLayout.SOUTH);
        heroMediaWrap.add(heroPhoto, BorderLayout.CENTER);
        heroMediaWrap.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                handleNavAction("NEW_ARRIVALS");
            }
        });
        hero.add(heroMediaWrap, BorderLayout.EAST);

        homePageContent.add(hero);
        homePageContent.add(Box.createVerticalStrut(28));

        // Department Cards (Women, Men, Footwear, Accessories)
        homePageContent.add(StorefrontWidgets.createSectionHeading(
            "CURATED DEPARTMENTS", "Shop by Collection", "View Full Catalog", () -> handleNavAction("SHOP")));
        homePageContent.add(Box.createVerticalStrut(12));
        homePageContent.add(buildDepartmentCardsGrid());
        homePageContent.add(Box.createVerticalStrut(28));

        // Trending Now Section
        homePageContent.add(StorefrontWidgets.createSectionHeading(
            "MOST COVETED", "Trending Fashion", "See All Trending", () -> handleNavAction("TRENDING")));
        homePageContent.add(Box.createVerticalStrut(12));

        JPanel trendingGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        trendingGrid.setOpaque(false);
        trendingGrid.setAlignmentX(0f);
        int tCount = 0;
        for (ProductItem p : allProducts) {
            if (p.isTrending() && tCount < 8) {
                trendingGrid.add(StorefrontWidgets.createProductCard(
                    p, store.isInWishlist(user.getUsername(), p.getSku()), cardListener()));
                tCount++;
            }
        }
        homePageContent.add(trendingGrid);
        homePageContent.add(Box.createVerticalStrut(28));

        // Editorial Promotional Fashion Photography Banners (Women, Men, Trending, Footwear)
        JPanel promoRow = new JPanel(new GridLayout(2, 2, 18, 16));
        promoRow.setOpaque(false);
        promoRow.setAlignmentX(0f);
        promoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 336));
        promoRow.add(createPromoCard(
            "WOMEN'S NEW COLLECTION",
            "Silk Dresses, Banarasi Sarees & Co-ords",
            "Curated silhouettes crafted in mulberry silk, Chanderi & Belgian linen.",
            "/images/banners/banner_women.jpg",
            () -> handleNavAction("WOMEN")
        ));
        promoRow.add(createPromoCard(
            "MEN'S NEW COLLECTION",
            "Italian Wool Blazers, Suits & Shirts",
            "Structured menswear tailoring, denim & contemporary festive kurtas.",
            "/images/banners/banner_men.jpg",
            () -> handleNavAction("MEN")
        ));
        promoRow.add(createPromoCard(
            "TRENDING STYLES",
            "Most Coveted Seasonal Looks",
            "Bestselling trench coats, tailored jumpsuits & client favorites.",
            "/images/banners/banner_trending.jpg",
            () -> handleNavAction("TRENDING")
        ));
        promoRow.add(createPromoCard(
            "FOOTWEAR COLLECTION",
            "Heels, Trainers, Oxfords & Boots",
            "Hand-finished Italian leather silhouettes built for everyday poise.",
            "/images/banners/banner_footwear.jpg",
            () -> handleNavAction("FOOTWEAR")
        ));
        homePageContent.add(promoRow);
        homePageContent.add(Box.createVerticalStrut(28));

        // New Arrivals Section
        homePageContent.add(StorefrontWidgets.createSectionHeading(
            "JUST LANDED", "New Arrivals", "Shop New Arrivals", () -> handleNavAction("NEW_ARRIVALS")));
        homePageContent.add(Box.createVerticalStrut(12));

        JPanel arrivalsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        arrivalsGrid.setOpaque(false);
        arrivalsGrid.setAlignmentX(0f);
        int nCount = 0;
        for (ProductItem p : allProducts) {
            if (p.isNewArrival() && nCount < 4) {
                arrivalsGrid.add(StorefrontWidgets.createProductCard(
                    p, store.isInWishlist(user.getUsername(), p.getSku()), cardListener()));
                nCount++;
            }
        }
        homePageContent.add(arrivalsGrid);
        homePageContent.add(Box.createVerticalStrut(28));

        // Full Storefront Catalog Grid directly on the Customer Shopping Page
        homePageContent.add(StorefrontWidgets.createSectionHeading(
            "COMPLETE FASHION CATALOG", "All Curated Products", "Filter & Sort View", () -> handleNavAction("SHOP")));
        homePageContent.add(Box.createVerticalStrut(10));

        RoundedPanel homeCatBar = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        homeCatBar.setLayout(new BoxLayout(homeCatBar, BoxLayout.Y_AXIS));
        homeCatBar.setAlignmentX(0f);
        homeCatBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        String[] homeCategories = {
            "All Products",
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
            "Traditional Wear"
        };
        JPanel homeCatPills = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        homeCatPills.setOpaque(false);
        homeCatPills.setAlignmentX(0f);

        List<ProductItem> homeCatalogFiltered = new ArrayList<>();
        for (ProductItem p : allProducts) {
            if (p.matchesSubcategory(homeCategoryFilter)) {
                homeCatalogFiltered.add(p);
            }
        }

        for (String cat : homeCategories) {
            SecondaryButton cb = new SecondaryButton(cat, ThemePalette.BORDER_BEIGE);
            cb.setActive(cat.equalsIgnoreCase(homeCategoryFilter), ThemePalette.ACCENT_ROSE);
            cb.setBorder(new EmptyBorder(5, 11, 5, 11));
            cb.addActionListener(e -> {
                homeCategoryFilter = cat;
                renderHomePage();
            });
            homeCatPills.add(cb);
        }
        homeCatBar.add(homeCatPills);
        homeCatBar.add(Box.createVerticalStrut(6));

        JLabel homeCatalogCount = new JLabel("Displaying " + homeCatalogFiltered.size() + " of " + allProducts.size()
            + " fashion products" + (!"All Products".equals(homeCategoryFilter) ? " in " + homeCategoryFilter : ""));
        homeCatalogCount.setFont(ThemePalette.FONT_SMALL);
        homeCatalogCount.setForeground(ThemePalette.TEXT_MUTED);
        homeCatalogCount.setAlignmentX(0f);
        homeCatBar.add(homeCatalogCount);

        homePageContent.add(homeCatBar);
        homePageContent.add(Box.createVerticalStrut(14));

        JPanel fullCatalogGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        fullCatalogGrid.setOpaque(false);
        fullCatalogGrid.setAlignmentX(0f);
        for (ProductItem p : homeCatalogFiltered) {
            fullCatalogGrid.add(StorefrontWidgets.createProductCard(
                p, store.isInWishlist(user.getUsername(), p.getSku()), cardListener()));
        }
        homePageContent.add(fullCatalogGrid);
        homePageContent.add(Box.createVerticalStrut(28));

        // Newsletter & Footer
        homePageContent.add(buildNewsletterSection());
        homePageContent.add(Box.createVerticalStrut(24));
        homePageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));

        homePageContent.revalidate();
        homePageContent.repaint();
    }

    private JPanel buildDepartmentCardsGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 16));
        grid.setOpaque(false);
        grid.setAlignmentX(0f);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        String[][] depts = {
            {"WOMEN", "Women's Fashion", "Dresses, Sarees, Western, Kurtis & Co-ords", "17 Subcategories"},
            {"MEN", "Men's Fashion", "Blazers, Suits, Shirts, Hoodies & Kurta Sets", "17 Subcategories"},
            {"FOOTWEAR", "Footwear", "Heels, Sneakers, Formal Shoes, Boots & Flats", "10 Subcategories"},
            {"ACCESSORIES", "Accessories", "Handbags, Watches, Sunglasses, Jewelry & Silk", "8 Collections"}
        };
        for (String[] d : depts) {
            RoundedPanel card = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            card.enableHoverBorder(ThemePalette.ACCENT_BURGUNDY);
            card.setLeftAccent(ThemePalette.ACCENT_BURGUNDY);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(new EmptyBorder(16, 18, 16, 16));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel tag = new JLabel(d[3].toUpperCase());
            tag.setFont(ThemePalette.FONT_BADGE);
            tag.setForeground(ThemePalette.ACCENT_BURGUNDY);
            tag.setAlignmentX(0f);
            card.add(tag);
            card.add(Box.createVerticalStrut(6));

            JLabel title = new JLabel(d[1]);
            title.setFont(ThemePalette.FONT_H2);
            title.setForeground(ThemePalette.TEXT_CHARCOAL);
            title.setAlignmentX(0f);
            card.add(title);
            card.add(Box.createVerticalStrut(6));

            JLabel desc = new JLabel("<html><body style='width:190px;'>" + d[2] + "</body></html>");
            desc.setFont(ThemePalette.FONT_SMALL);
            desc.setForeground(ThemePalette.TEXT_MUTED);
            desc.setAlignmentX(0f);
            card.add(desc);

            card.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { handleNavAction(d[0]); }
            });
            grid.add(card);
        }
        return grid;
    }

    private RoundedPanel createPromoCard(String eye, String title, String body, String bannerResourcePath, Runnable onClick) {
        RoundedPanel card = new RoundedPanel(18, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        card.enableHoverBorder(ThemePalette.ACCENT_BURGUNDY);
        card.setLeftAccent(ThemePalette.ACCENT_BURGUNDY);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(14, 20, 14, 14));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel eLbl = new JLabel(eye);
        eLbl.setFont(ThemePalette.FONT_BADGE);
        eLbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
        eLbl.setAlignmentX(0f);
        textCol.add(eLbl);
        textCol.add(Box.createVerticalStrut(6));

        JLabel tLbl = new JLabel("<html><body style='width:290px;'>" + title + "</body></html>");
        tLbl.setFont(ThemePalette.FONT_H2);
        tLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        tLbl.setAlignmentX(0f);
        textCol.add(tLbl);
        textCol.add(Box.createVerticalStrut(6));

        JLabel bLbl = new JLabel("<html><body style='width:290px;'>" + body + "</body></html>");
        bLbl.setFont(ThemePalette.FONT_SMALL);
        bLbl.setForeground(ThemePalette.TEXT_MUTED);
        bLbl.setAlignmentX(0f);
        textCol.add(bLbl);
        card.add(textCol, BorderLayout.CENTER);

        ProductArtworkPanel bannerThumb = ProductArtworkPanel.forBanner(bannerResourcePath, 12, false);
        bannerThumb.setPreferredSize(new Dimension(180, 130));
        card.add(bannerThumb, BorderLayout.EAST);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { onClick.run(); }
        });
        return card;
    }

    private RoundedPanel buildNewsletterSection() {
        RoundedPanel box = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        box.setLayout(new BorderLayout(24, 0));
        box.setAlignmentX(0f);
        box.setBorder(new EmptyBorder(22, 26, 22, 26));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Join the NEXUS LUXE Atelier List");
        title.setFont(ThemePalette.FONT_H2);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        left.add(title);
        left.add(Box.createVerticalStrut(4));
        JLabel desc = new JLabel("Receive seasonal lookbooks, private trunk show invites, and early new-arrival access.");
        desc.setFont(ThemePalette.FONT_SMALL);
        desc.setForeground(ThemePalette.TEXT_MUTED);
        left.add(desc);
        box.add(left, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        right.setOpaque(false);
        ModernField emailInput = new ModernField("Enter your email address", ModernField.IconType.MAIL);
        emailInput.setPreferredSize(new Dimension(250, 42));
        right.add(emailInput);

        PrimaryButton subBtn = new PrimaryButton("Subscribe");
        subBtn.setPreferredSize(new Dimension(120, 42));
        subBtn.addActionListener(e -> {
            String email = emailInput.getText().trim();
            if (store.addNewsletterPreview(email)) {
                emailInput.setText("");
                showToast("Subscribed " + email + " to NEXUS LUXE Lookbook updates.", StatusToastBanner.Type.SUCCESS);
            } else {
                emailInput.setErrorState(true);
                showToast("Please enter a valid email address.", StatusToastBanner.Type.ERROR);
            }
        });
        right.add(subBtn);
        box.add(right, BorderLayout.EAST);
        return box;
    }

    // =========================================================================
    // 2. WOMEN / MEN / FOOTWEAR / ACCESSORIES / NEW ARRIVALS / TRENDING / SHOP
    // =========================================================================
    private void renderCollectionPage() {
        collectionPageContent.removeAll();

        // Department Banner
        String bannerEyebrow = "CURATED COLLECTION";
        String bannerTitle = "All Fashion Collections";
        String bannerCopy = "Browse every luxury garment, footwear piece, and signature accessory across NEXUS LUXE.";
        String deptBannerPath = "/images/banners/hero_seasonal.jpg";
        if ("WOMEN".equals(activeDepartment)) {
            bannerEyebrow = "WOMEN'S COUTURE & READY-TO-WEAR";
            bannerTitle = "Women's Fashion Collection";
            bannerCopy = "Western Wear, Dresses, Sarees, Kurtis, Co-ord Sets, Formal & Party Wear crafted in silk, linen, and velvet.";
            deptBannerPath = "/images/banners/banner_women.jpg";
        } else if ("MEN".equals(activeDepartment)) {
            bannerEyebrow = "MEN'S SARTORIAL & CASUAL EDIT";
            bannerTitle = "Men's Fashion Collection";
            bannerCopy = "Tailored Blazers, Three-Piece Suits, Formal & Casual Shirts, Chinos, Hoodies, Jackets, and Kurta Sets.";
            deptBannerPath = "/images/banners/banner_men.jpg";
        } else if ("FOOTWEAR".equals(activeDepartment)) {
            bannerEyebrow = "ARTISANAL SHOEMAKING";
            bannerTitle = "Luxury Footwear Collection";
            bannerCopy = "Italian suede heels, hand-stitched Nappa sneakers, Goodyear-welted Oxfords, boots, sandals & sports shoes.";
            deptBannerPath = "/images/banners/banner_footwear.jpg";
        } else if ("ACCESSORIES".equals(activeDepartment)) {
            bannerEyebrow = "SIGNATURE FINISHING TOUCHES";
            bannerTitle = "Fashion Accessories Collection";
            bannerCopy = "Structured leather handbags, sapphire dress watches, tortoiseshell sunglasses, fine jewelry, scarves & fragrance.";
            deptBannerPath = "/images/accessories/nxa_401_handbag.jpg";
        } else if (newArrivalsOnly) {
            bannerEyebrow = "SEASONAL LAUNCH";
            bannerTitle = "New Arrivals";
            bannerCopy = "Freshly arrived seasonal pieces across Women's, Men's, Footwear, and Accessories.";
            deptBannerPath = "/images/banners/hero_seasonal.jpg";
        } else if (trendingOnly) {
            bannerEyebrow = "CLIENT FAVORITES";
            bannerTitle = "Trending Now";
            bannerCopy = "Our most sought-after silhouettes and statement accessories of the season.";
            deptBannerPath = "/images/banners/banner_trending.jpg";
        }

        RoundedPanel banner = new RoundedPanel(18, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        banner.setLeftAccent(ThemePalette.ACCENT_BURGUNDY);
        banner.setLayout(new BorderLayout(18, 0));
        banner.setAlignmentX(0f);
        banner.setBorder(new EmptyBorder(16, 24, 16, 16));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 146));

        JPanel bLeft = new JPanel();
        bLeft.setOpaque(false);
        bLeft.setLayout(new BoxLayout(bLeft, BoxLayout.Y_AXIS));
        JLabel be = new JLabel(bannerEyebrow);
        be.setFont(ThemePalette.FONT_BADGE);
        be.setForeground(ThemePalette.ACCENT_BURGUNDY);
        be.setAlignmentX(0f);
        bLeft.add(be);
        bLeft.add(Box.createVerticalStrut(4));
        JLabel bt = new JLabel(bannerTitle);
        bt.setFont(ThemePalette.FONT_H1);
        bt.setForeground(ThemePalette.TEXT_CHARCOAL);
        bt.setAlignmentX(0f);
        bLeft.add(bt);
        bLeft.add(Box.createVerticalStrut(4));
        JLabel bc = new JLabel("<html><body style='width:680px;'>" + bannerCopy + "</body></html>");
        bc.setFont(ThemePalette.FONT_SMALL);
        bc.setForeground(ThemePalette.TEXT_MUTED);
        bc.setAlignmentX(0f);
        bLeft.add(bc);
        banner.add(bLeft, BorderLayout.CENTER);

        ProductArtworkPanel deptBannerImg = ProductArtworkPanel.forBanner(deptBannerPath, 12, false);
        deptBannerImg.setPreferredSize(new Dimension(240, 114));
        banner.add(deptBannerImg, BorderLayout.EAST);

        collectionPageContent.add(banner);
        collectionPageContent.add(Box.createVerticalStrut(14));

        // Subcategory Pills + Filters Card
        RoundedPanel filterShell = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        filterShell.setLayout(new BoxLayout(filterShell, BoxLayout.Y_AXIS));
        filterShell.setAlignmentX(0f);
        filterShell.setBorder(new EmptyBorder(14, 16, 14, 16));

        // Department & 12-Category quick-switch when viewing ALL / NEW_ARRIVALS / TRENDING
        if ("ALL".equals(activeDepartment)) {
            JPanel deptRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            deptRow.setOpaque(false);
            deptRow.setAlignmentX(0f);
            for (String dept : new String[]{"ALL", "WOMEN", "MEN", "FOOTWEAR", "ACCESSORIES"}) {
                SecondaryButton db = new SecondaryButton("ALL".equals(dept) ? "All Departments" : dept, ThemePalette.BORDER_BEIGE);
                boolean sel = dept.equals(activeDepartment);
                db.setActive(sel, ThemePalette.ACCENT_ROSE);
                db.addActionListener(e -> {
                    activeDepartment = dept;
                    selectedSubcategory = "All";
                    renderCollectionPage();
                });
                deptRow.add(db);
            }
            filterShell.add(deptRow);

            JPanel catRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
            catRow.setOpaque(false);
            catRow.setAlignmentX(0f);
            for (String sub : new String[]{
                "All", "Men's Fashion", "Women's Fashion", "Shirts & T-Shirts", "Dresses & Kurtis",
                "Jeans & Trousers", "Jackets & Hoodies", "Shoes & Sneakers", "Handbags",
                "Watches", "Sunglasses", "Fashion Accessories", "Traditional Wear"
            }) {
                SecondaryButton sb = new SecondaryButton(sub, ThemePalette.BORDER_BEIGE);
                sb.setActive(sub.equalsIgnoreCase(selectedSubcategory), ThemePalette.ACCENT_ROSE);
                sb.setBorder(new EmptyBorder(5, 11, 5, 11));
                sb.addActionListener(e -> {
                    selectedSubcategory = sub;
                    renderCollectionPage();
                });
                catRow.add(sb);
            }
            filterShell.add(catRow);
        } else {
            // All subcategories for the active department (wrapping cleanly across rows)
            List<String> subcats = store.getSubcategoriesForDepartment(activeDepartment);
            JPanel subWrap = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 6));
            subWrap.setOpaque(false);
            subWrap.setAlignmentX(0f);
            for (String sub : subcats) {
                SecondaryButton sb = new SecondaryButton(sub, ThemePalette.BORDER_BEIGE);
                boolean sel = sub.equalsIgnoreCase(selectedSubcategory);
                sb.setActive(sel, ThemePalette.ACCENT_ROSE);
                sb.setBorder(new EmptyBorder(5, 11, 5, 11));
                sb.addActionListener(e -> {
                    selectedSubcategory = sub;
                    renderCollectionPage();
                });
                subWrap.add(sb);
            }
            filterShell.add(subWrap);
        }

        filterShell.add(Box.createVerticalStrut(8));

        // Search + Size + Price + Sort + Sale Filter Row
        JPanel ctrlRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 4));
        ctrlRow.setOpaque(false);
        ctrlRow.setAlignmentX(0f);

        ModernField localSearch = new ModernField("Filter items by name or fabric...", ModernField.IconType.SEARCH);
        localSearch.setText(searchQuery);
        localSearch.setPreferredSize(new Dimension(220, 38));
        localSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchQuery = localSearch.getText().trim();
                    renderCollectionPage();
                }
            }
        });
        ctrlRow.add(localSearch);

        String[] sizeOpts = {"All Sizes", "XS", "S", "M", "L", "XL", "UK 6", "UK 7", "UK 8", "One Size"};
        JComboBox<String> sizeBox = createCombo(sizeOpts);
        sizeBox.setSelectedItem("ALL".equals(sizeFilter) ? "All Sizes" : sizeFilter);
        sizeBox.addActionListener(e -> {
            String sel = (String) sizeBox.getSelectedItem();
            sizeFilter = "All Sizes".equals(sel) ? "ALL" : sel;
            renderCollectionPage();
        });
        ctrlRow.add(sizeBox);

        String[] priceOpts = {"All Prices", "Under ₹1,000", "₹1,000 – ₹2,500", "₹2,500 – ₹4,999"};
        JComboBox<String> priceBox = createCombo(priceOpts);
        priceBox.setSelectedIndex(
            "UNDER_150".equals(priceRangeFilter) ? 1 :
            "150_300".equals(priceRangeFilter) ? 2 :
            "OVER_300".equals(priceRangeFilter) ? 3 : 0
        );
        priceBox.addActionListener(e -> {
            int i = priceBox.getSelectedIndex();
            priceRangeFilter = i == 1 ? "UNDER_150" : i == 2 ? "150_300" : i == 3 ? "OVER_300" : "ALL";
            renderCollectionPage();
        });
        ctrlRow.add(priceBox);

        String[] sortOpts = {"Sort: Featured", "Price: Low to High", "Price: High to Low", "Top Rated"};
        JComboBox<String> sortBox = createCombo(sortOpts);
        sortBox.setSelectedIndex(
            "PRICE_ASC".equals(sortOption) ? 1 :
            "PRICE_DESC".equals(sortOption) ? 2 :
            "RATING".equals(sortOption) ? 3 : 0
        );
        sortBox.addActionListener(e -> {
            int i = sortBox.getSelectedIndex();
            sortOption = i == 1 ? "PRICE_ASC" : i == 2 ? "PRICE_DESC" : i == 3 ? "RATING" : "FEATURED";
            renderCollectionPage();
        });
        ctrlRow.add(sortBox);

        SecondaryButton saleBtn = new SecondaryButton(saleOnly ? "✓ On Sale" : "On Sale", ThemePalette.BORDER_BEIGE);
        saleBtn.setActive(saleOnly, ThemePalette.ACCENT_ROSE);
        saleBtn.addActionListener(e -> {
            saleOnly = !saleOnly;
            renderCollectionPage();
        });
        ctrlRow.add(saleBtn);

        SecondaryButton applyBtn = new SecondaryButton("Apply", ThemePalette.ACCENT_BURGUNDY);
        applyBtn.addActionListener(e -> {
            searchQuery = localSearch.getText().trim();
            renderCollectionPage();
        });
        ctrlRow.add(applyBtn);

        filterShell.add(ctrlRow);
        collectionPageContent.add(filterShell);
        collectionPageContent.add(Box.createVerticalStrut(14));

        List<ProductItem> results = getFilteredProducts();
        JLabel countLbl = new JLabel("Showing " + results.size() + " fashion piece" + (results.size() == 1 ? "" : "s")
            + (!"All".equals(selectedSubcategory) ? " in " + selectedSubcategory : ""));
        countLbl.setFont(ThemePalette.FONT_SMALL);
        countLbl.setForeground(ThemePalette.TEXT_MUTED);
        countLbl.setAlignmentX(0f);
        collectionPageContent.add(countLbl);
        collectionPageContent.add(Box.createVerticalStrut(10));

        if (results.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setAlignmentX(0f);
            empty.setBorder(new EmptyBorder(36, 28, 36, 28));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

            JLabel et = new JLabel("No matching pieces found");
            et.setFont(ThemePalette.FONT_H2);
            et.setForeground(ThemePalette.TEXT_CHARCOAL);
            et.setAlignmentX(0.5f);
            empty.add(et);
            empty.add(Box.createVerticalStrut(8));

            JLabel es = new JLabel("Try another subcategory, size, or price filter.");
            es.setFont(ThemePalette.FONT_SMALL);
            es.setForeground(ThemePalette.TEXT_MUTED);
            es.setAlignmentX(0.5f);
            empty.add(es);
            empty.add(Box.createVerticalStrut(14));

            PrimaryButton reset = new PrimaryButton("Reset Filters");
            reset.setAlignmentX(0.5f);
            reset.addActionListener(e -> {
                selectedSubcategory = "All";
                searchQuery = "";
                sizeFilter = "ALL";
                priceRangeFilter = "ALL";
                saleOnly = false;
                renderCollectionPage();
            });
            empty.add(reset);
            collectionPageContent.add(empty);
        } else {
            JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
            grid.setOpaque(false);
            grid.setAlignmentX(0f);
            for (ProductItem p : results) {
                grid.add(StorefrontWidgets.createProductCard(
                    p, store.isInWishlist(user.getUsername(), p.getSku()), cardListener()));
            }
            collectionPageContent.add(grid);
        }

        collectionPageContent.add(Box.createVerticalStrut(28));
        collectionPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        collectionPageContent.revalidate();
        collectionPageContent.repaint();
    }

    private JComboBox<String> createCombo(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(ThemePalette.FONT_SMALL);
        box.setBackground(ThemePalette.CARD_WHITE);
        box.setForeground(ThemePalette.TEXT_CHARCOAL);
        box.setPreferredSize(new Dimension(150, 38));
        return box;
    }

    private List<ProductItem> getFilteredProducts() {
        List<ProductItem> list = new ArrayList<>();
        String q = searchQuery == null ? "" : searchQuery.toLowerCase();

        for (ProductItem p : store.getSampleProducts()) {
            boolean deptOk = "ALL".equalsIgnoreCase(activeDepartment) || p.getDepartment().equalsIgnoreCase(activeDepartment);
            boolean subOk = p.matchesSubcategory(selectedSubcategory);
            boolean newOk = !newArrivalsOnly || p.isNewArrival();
            boolean trendOk = !trendingOnly || p.isTrending();
            boolean saleOk = !saleOnly || p.hasDiscount();
            boolean sizeOk = "ALL".equals(sizeFilter) || p.getSizes().contains(sizeFilter);
            boolean qOk = q.isEmpty() || p.getName().toLowerCase().contains(q)
                || p.getSubcategory().toLowerCase().contains(q)
                || p.getDescription().toLowerCase().contains(q);

            boolean priceOk = true;
            if ("UNDER_150".equals(priceRangeFilter)) priceOk = p.getPrice() < 1000;
            else if ("150_300".equals(priceRangeFilter)) priceOk = p.getPrice() >= 1000 && p.getPrice() <= 2500;
            else if ("OVER_300".equals(priceRangeFilter)) priceOk = p.getPrice() > 2500 && p.getPrice() < 5000;

            if (deptOk && subOk && newOk && trendOk && saleOk && sizeOk && qOk && priceOk) {
                list.add(p);
            }
        }

        if ("PRICE_ASC".equals(sortOption)) {
            list.sort(Comparator.comparingInt(ProductItem::getPrice));
        } else if ("PRICE_DESC".equals(sortOption)) {
            list.sort(Comparator.comparingInt(ProductItem::getPrice).reversed());
        } else if ("RATING".equals(sortOption)) {
            list.sort(Comparator.comparingDouble(ProductItem::getRating).reversed());
        }
        return list;
    }

    // =========================================================================
    // 3. PRODUCT DETAILS PAGE (SIZE, LIVE COLOR SWATCHES, ADD TO CART, BUY NOW)
    // =========================================================================
    private void renderDetailsPage() {
        detailsPageContent.removeAll();
        if (selectedProduct == null) {
            List<ProductItem> all = store.getSampleProducts();
            if (!all.isEmpty()) selectedProduct = all.get(0);
        }
        ProductItem p = selectedProduct;
        if (p == null) return;

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(0f);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel crumb = new JLabel("Home  /  " + p.getDepartment() + "  /  " + p.getSubcategory() + "  /  " + p.getName());
        crumb.setFont(ThemePalette.FONT_SMALL);
        crumb.setForeground(ThemePalette.TEXT_MUTED);
        topRow.add(crumb, BorderLayout.WEST);

        SecondaryButton backBtn = new SecondaryButton("← Back to Collection", ThemePalette.BORDER_BEIGE);
        backBtn.addActionListener(e -> handleNavAction(p.getDepartment()));
        topRow.add(backBtn, BorderLayout.EAST);
        detailsPageContent.add(topRow);
        detailsPageContent.add(Box.createVerticalStrut(14));

        RoundedPanel detailCard = new RoundedPanel(20, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        detailCard.setLayout(new GridLayout(1, 2, 28, 0));
        detailCard.setAlignmentX(0f);
        detailCard.setBorder(new EmptyBorder(26, 26, 26, 26));
        detailCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 595));

        JPanel galleryCol = new JPanel(new BorderLayout(0, 12));
        galleryCol.setOpaque(false);

        final ProductArtworkPanel bigArt = new ProductArtworkPanel(p, 16);
        bigArt.setPreferredSize(new Dimension(430, 415));
        galleryCol.add(bigArt, BorderLayout.CENTER);

        JPanel thumbStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        thumbStrip.setOpaque(false);
        List<String> galleryUrls = p.getGalleryImages();
        List<RoundedPanel> thumbFrames = new ArrayList<>();
        for (int ti = 0; ti < galleryUrls.size(); ti++) {
            final String imgUrl = galleryUrls.get(ti);
            final RoundedPanel tf = new RoundedPanel(12, ThemePalette.BG_CREAM,
                    ti == 0 ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.BORDER_BEIGE);
            tf.setLayout(new BorderLayout());
            tf.setPreferredSize(new Dimension(78, 78));
            tf.setBorder(new EmptyBorder(4, 4, 4, 4));
            tf.setCursor(new Cursor(Cursor.HAND_CURSOR));
            ProductArtworkPanel tp = new ProductArtworkPanel(imgUrl, 10);
            tf.add(tp, BorderLayout.CENTER);
            thumbFrames.add(tf);
            tf.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    bigArt.setImagePath(imgUrl);
                    for (RoundedPanel f : thumbFrames) {
                        f.setBorderColor(f == tf ? ThemePalette.ACCENT_BURGUNDY : ThemePalette.BORDER_BEIGE);
                        f.repaint();
                    }
                }
            });
            thumbStrip.add(tf);
        }
        galleryCol.add(thumbStrip, BorderLayout.SOUTH);
        detailCard.add(galleryCol);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tags.setOpaque(false);
        tags.setAlignmentX(0f);
        tags.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        tags.add(StorefrontWidgets.createTagLabel(p.getDepartment() + " • " + p.getSubcategory(), ThemePalette.BG_CREAM, ThemePalette.ACCENT_BURGUNDY));
        tags.add(StorefrontWidgets.createTagLabel("SKU: " + p.getSku(), ThemePalette.BG_CREAM, ThemePalette.TEXT_CHARCOAL));
        tags.add(StorefrontWidgets.createTagLabel(p.getStockStatusLabel(), ThemePalette.BG_CREAM,
            p.getStockQty() > 3 ? ThemePalette.SEMANTIC_SAGE : ThemePalette.SEMANTIC_AMBER));
        right.add(tags);
        right.add(Box.createVerticalStrut(10));

        JLabel nameLbl = new JLabel("<html><body style='width:440px;'>" + p.getName() + "</body></html>");
        nameLbl.setFont(ThemePalette.FONT_H1);
        nameLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        nameLbl.setAlignmentX(0f);
        right.add(nameLbl);
        right.add(Box.createVerticalStrut(6));

        JLabel ratingLbl = new JLabel("Rating " + String.format("%.1f", p.getRating()) + " / 5.0  •  " + p.getReviewCount() + " Client Reviews");
        ratingLbl.setFont(ThemePalette.FONT_SMALL);
        ratingLbl.setForeground(ThemePalette.SEMANTIC_AMBER);
        ratingLbl.setAlignmentX(0f);
        right.add(ratingLbl);
        right.add(Box.createVerticalStrut(12));

        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(0f);
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel priceLbl = new JLabel(ThemePalette.formatInr(p.getPrice()));
        priceLbl.setFont(ThemePalette.FONT_H1);
        priceLbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
        priceRow.add(priceLbl);
        if (p.hasDiscount()) {
            JLabel orig = new JLabel("<html><strike>" + ThemePalette.formatInr(p.getOriginalPrice()) + "</strike></html>");
            orig.setFont(ThemePalette.FONT_BODY);
            orig.setForeground(ThemePalette.TEXT_MUTED);
            priceRow.add(orig);
            priceRow.add(StorefrontWidgets.createTagLabel("SAVE " + p.getDiscountPercent() + "%", ThemePalette.ACCENT_ROSE, ThemePalette.TEXT_CHARCOAL));
        }
        right.add(priceRow);
        right.add(Box.createVerticalStrut(10));

        JLabel descLbl = new JLabel("<html><body style='width:450px;'>" + p.getDescription() + "</body></html>");
        descLbl.setFont(ThemePalette.FONT_BODY);
        descLbl.setForeground(ThemePalette.TEXT_MUTED);
        descLbl.setAlignmentX(0f);
        right.add(descLbl);
        right.add(Box.createVerticalStrut(12));

        // Interactive Size Selector
        final String[] chosenSize = {p.getSizes().isEmpty() ? "Standard" : p.getSizes().get(0)};
        JLabel szTitle = new JLabel("SELECT SIZE");
        szTitle.setFont(ThemePalette.FONT_LABEL);
        szTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        szTitle.setAlignmentX(0f);
        right.add(szTitle);
        right.add(Box.createVerticalStrut(6));

        JPanel sizeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        sizeRow.setOpaque(false);
        sizeRow.setAlignmentX(0f);
        sizeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        List<SecondaryButton> sizeBtns = new ArrayList<>();
        for (String sz : p.getSizes()) {
            SecondaryButton sb = new SecondaryButton(sz, ThemePalette.BORDER_BEIGE);
            sb.setActive(sz.equals(chosenSize[0]), ThemePalette.ACCENT_ROSE);
            sb.addActionListener(e -> {
                chosenSize[0] = sz;
                for (SecondaryButton b : sizeBtns) {
                    b.setActive(b.getText().equals(chosenSize[0]), ThemePalette.ACCENT_ROSE);
                }
            });
            sizeBtns.add(sb);
            sizeRow.add(sb);
        }
        right.add(sizeRow);
        right.add(Box.createVerticalStrut(10));

        // Interactive Color Option Selector (updates garment illustration live!)
        final String[] chosenColor = {p.getColors().isEmpty() ? "Burgundy" : p.getColors().get(0)};
        JLabel colTitle = new JLabel("SELECT COLOR: " + chosenColor[0]);
        colTitle.setFont(ThemePalette.FONT_LABEL);
        colTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        colTitle.setAlignmentX(0f);
        right.add(colTitle);
        right.add(Box.createVerticalStrut(6));

        JPanel colorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        colorRow.setOpaque(false);
        colorRow.setAlignmentX(0f);
        colorRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        List<SecondaryButton> colorBtns = new ArrayList<>();
        for (String col : p.getColors()) {
            SecondaryButton cb = new SecondaryButton(col, ThemePalette.colorForName(col));
            cb.setActive(col.equals(chosenColor[0]), ThemePalette.ACCENT_ROSE);
            cb.addActionListener(e -> {
                chosenColor[0] = col;
                colTitle.setText("SELECT COLOR: " + col);
                bigArt.setActiveColorName(col);
                for (SecondaryButton b : colorBtns) {
                    b.setActive(b.getText().equals(chosenColor[0]), ThemePalette.ACCENT_ROSE);
                }
            });
            colorBtns.add(cb);
            colorRow.add(cb);
        }
        right.add(colorRow);
        right.add(Box.createVerticalStrut(10));

        // Specs Card
        RoundedPanel specCard = new RoundedPanel(10, ThemePalette.BG_IVORY, ThemePalette.BORDER_BEIGE);
        specCard.setShadowEnabled(false);
        specCard.setLayout(new BoxLayout(specCard, BoxLayout.Y_AXIS));
        specCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        specCard.setAlignmentX(0f);
        specCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        for (String spec : p.getSpecs().split("\\|")) {
            JLabel sl = new JLabel("•  " + spec.trim());
            sl.setFont(ThemePalette.FONT_SMALL);
            sl.setForeground(ThemePalette.TEXT_CHARCOAL);
            specCard.add(sl);
        }
        right.add(specCard);
        right.add(Box.createVerticalGlue());

        // Quantity + Wishlist + Add to Cart + Buy Now
        final int[] qty = {1};
        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyRow.setOpaque(false);
        qtyRow.setAlignmentX(0f);
        qtyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel qtyTitle = new JLabel("Quantity:");
        qtyTitle.setFont(ThemePalette.FONT_BODY_BOLD);
        qtyTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        qtyRow.add(qtyTitle);

        SecondaryButton minus = new SecondaryButton("−", ThemePalette.BORDER_BEIGE);
        JLabel qtyValue = new JLabel("  1  ");
        qtyValue.setFont(ThemePalette.FONT_BODY_BOLD);
        qtyValue.setForeground(ThemePalette.TEXT_CHARCOAL);
        SecondaryButton plus = new SecondaryButton("+", ThemePalette.BORDER_BEIGE);

        minus.addActionListener(e -> {
            if (qty[0] > 1) {
                qty[0]--;
                qtyValue.setText("  " + qty[0] + "  ");
            }
        });
        plus.addActionListener(e -> {
            if (qty[0] < Math.max(1, p.getStockQty())) {
                qty[0]++;
                qtyValue.setText("  " + qty[0] + "  ");
            }
        });
        qtyRow.add(minus);
        qtyRow.add(qtyValue);
        qtyRow.add(plus);

        boolean wish = store.isInWishlist(user.getUsername(), p.getSku());
        SecondaryButton wishBtn = new SecondaryButton(wish ? "♥ Saved in Wishlist" : "♡ Add to Wishlist", ThemePalette.ACCENT_ROSE);
        wishBtn.addActionListener(e -> {
            boolean saved = store.toggleWishlist(user.getUsername(), p.getSku());
            wishBtn.setText(saved ? "♥ Saved in Wishlist" : "♡ Add to Wishlist");
            refreshNavBadges();
        });
        qtyRow.add(wishBtn);
        right.add(qtyRow);
        right.add(Box.createVerticalStrut(10));

        JPanel ctaRow = new JPanel(new GridLayout(1, 2, 12, 0));
        ctaRow.setOpaque(false);
        ctaRow.setAlignmentX(0f);
        ctaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        boolean available = p.getStockQty() > 0;
        PrimaryButton addBtn = new PrimaryButton(available ? "Add to Cart" : "Out of Stock");
        addBtn.setEnabled(available);
        addBtn.addActionListener(e -> {
            store.addToCart(user.getUsername(), p, chosenSize[0], chosenColor[0], qty[0]);
            refreshNavBadges();
            showToast("Added " + qty[0] + " × " + p.getName() + " (" + chosenSize[0] + ", " + chosenColor[0] + ") to bag.", StatusToastBanner.Type.SUCCESS);
        });
        ctaRow.add(addBtn);

        SecondaryButton buyNowBtn = new SecondaryButton("Buy Now →", ThemePalette.ACCENT_BURGUNDY);
        buyNowBtn.setFont(ThemePalette.FONT_BODY_BOLD);
        buyNowBtn.setForeground(ThemePalette.ACCENT_BURGUNDY);
        buyNowBtn.setEnabled(available);
        buyNowBtn.addActionListener(e -> {
            store.addToCart(user.getUsername(), p, chosenSize[0], chosenColor[0], qty[0]);
            refreshNavBadges();
            navigateTo("CHECKOUT");
        });
        ctaRow.add(buyNowBtn);
        right.add(ctaRow);

        detailCard.add(right);
        detailsPageContent.add(detailCard);
        detailsPageContent.add(Box.createVerticalStrut(26));

        detailsPageContent.add(StorefrontWidgets.createSectionHeading(
            "COMPLETE THE LOOK", "Related Fashion Pieces", "Browse " + p.getDepartment(), () -> handleNavAction(p.getDepartment())));
        detailsPageContent.add(Box.createVerticalStrut(12));

        JPanel relatedGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        relatedGrid.setOpaque(false);
        relatedGrid.setAlignmentX(0f);
        int count = 0;
        for (ProductItem other : store.getSampleProducts()) {
            if (!other.getSku().equals(p.getSku()) && other.getDepartment().equals(p.getDepartment()) && count < 4) {
                relatedGrid.add(StorefrontWidgets.createProductCard(
                    other, store.isInWishlist(user.getUsername(), other.getSku()), cardListener()));
                count++;
            }
        }
        detailsPageContent.add(relatedGrid);
        detailsPageContent.add(Box.createVerticalStrut(26));
        detailsPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        detailsPageContent.revalidate();
        detailsPageContent.repaint();
    }

    // =========================================================================
    // 4. SHOPPING CART PAGE
    // =========================================================================
    private void renderCartPage() {
        cartPageContent.removeAll();
        cartPageContent.add(StorefrontWidgets.createSectionHeading(
            "YOUR SHOPPING BAG", "Shopping Cart", "Continue Shopping", () -> handleNavAction("SHOP")));
        cartPageContent.add(Box.createVerticalStrut(16));

        List<CartLine> items = store.getCart(user.getUsername());
        if (items.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setAlignmentX(0f);
            empty.setBorder(new EmptyBorder(46, 36, 46, 36));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

            JLabel tag = StorefrontWidgets.createTagLabel("EMPTY BAG", ThemePalette.BG_CREAM, ThemePalette.ACCENT_BURGUNDY);
            tag.setAlignmentX(0.5f);
            empty.add(tag);
            empty.add(Box.createVerticalStrut(10));

            JLabel title = new JLabel("Your shopping bag is currently empty");
            title.setFont(ThemePalette.FONT_H2);
            title.setForeground(ThemePalette.TEXT_CHARCOAL);
            title.setAlignmentX(0.5f);
            empty.add(title);
            empty.add(Box.createVerticalStrut(6));

            JLabel sub = new JLabel("Explore Women's Fashion, Men's Tailoring, Footwear, and Accessories to add pieces.");
            sub.setFont(ThemePalette.FONT_SMALL);
            sub.setForeground(ThemePalette.TEXT_MUTED);
            sub.setAlignmentX(0.5f);
            empty.add(sub);
            empty.add(Box.createVerticalStrut(18));

            PrimaryButton browseBtn = new PrimaryButton("Explore Collections");
            browseBtn.setAlignmentX(0.5f);
            browseBtn.addActionListener(e -> handleNavAction("SHOP"));
            empty.add(browseBtn);
            cartPageContent.add(empty);
        } else {
            JPanel layout = new JPanel(new BorderLayout(24, 0));
            layout.setOpaque(false);
            layout.setAlignmentX(0f);

            JPanel itemsCol = new JPanel();
            itemsCol.setOpaque(false);
            itemsCol.setLayout(new BoxLayout(itemsCol, BoxLayout.Y_AXIS));

            for (CartLine ci : items) {
                ProductItem p = ci.getProduct();
                RoundedPanel row = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
                row.setLayout(new BorderLayout(16, 0));
                row.setBorder(new EmptyBorder(14, 16, 14, 16));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));

                ProductArtworkPanel thumb = new ProductArtworkPanel(p, 12);
                thumb.setActiveColorName(ci.getSelectedColor());
                thumb.setPreferredSize(new Dimension(92, 88));
                row.add(thumb, BorderLayout.WEST);

                JPanel mid = new JPanel();
                mid.setOpaque(false);
                mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
                JLabel cat = new JLabel(p.getDepartment() + " • " + p.getSubcategory().toUpperCase());
                cat.setFont(ThemePalette.FONT_BADGE);
                cat.setForeground(ThemePalette.ACCENT_BURGUNDY);
                mid.add(cat);
                mid.add(Box.createVerticalStrut(4));

                JLabel nm = new JLabel(p.getName());
                nm.setFont(ThemePalette.FONT_CARD_TITLE);
                nm.setForeground(ThemePalette.TEXT_CHARCOAL);
                mid.add(nm);
                mid.add(Box.createVerticalStrut(4));

                JLabel variant = new JLabel("Size: " + ci.getSelectedSize() + "  •  Color: " + ci.getSelectedColor()
                    + "  •  Unit: " + ThemePalette.formatInr(p.getPrice()));
                variant.setFont(ThemePalette.FONT_SMALL);
                variant.setForeground(ThemePalette.TEXT_MUTED);
                mid.add(variant);
                row.add(mid, BorderLayout.CENTER);

                JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 24));
                controls.setOpaque(false);

                SecondaryButton dec = new SecondaryButton("−", ThemePalette.BORDER_BEIGE);
                dec.addActionListener(e -> {
                    store.updateCartQuantity(user.getUsername(), ci, ci.getQuantity() - 1);
                    refreshNavBadges();
                    renderCartPage();
                });
                JLabel qLbl = new JLabel(String.valueOf(ci.getQuantity()));
                qLbl.setFont(ThemePalette.FONT_BODY_BOLD);
                qLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
                SecondaryButton inc = new SecondaryButton("+", ThemePalette.BORDER_BEIGE);
                inc.addActionListener(e -> {
                    store.updateCartQuantity(user.getUsername(), ci, ci.getQuantity() + 1);
                    refreshNavBadges();
                    renderCartPage();
                });

                JLabel lineTotal = new JLabel(ThemePalette.formatInr(ci.getLineTotal()));
                lineTotal.setFont(ThemePalette.FONT_PRICE);
                lineTotal.setForeground(ThemePalette.ACCENT_BURGUNDY);
                lineTotal.setPreferredSize(new Dimension(85, 28));

                SecondaryButton remove = new SecondaryButton("Remove", ThemePalette.ACCENT_ROSE);
                remove.setForeground(ThemePalette.SEMANTIC_CRIMSON);
                remove.addActionListener(e -> {
                    store.removeCartLine(user.getUsername(), ci);
                    refreshNavBadges();
                    renderCartPage();
                });

                controls.add(dec);
                controls.add(qLbl);
                controls.add(inc);
                controls.add(lineTotal);
                controls.add(remove);
                row.add(controls, BorderLayout.EAST);

                itemsCol.add(row);
                itemsCol.add(Box.createVerticalStrut(12));
            }
            layout.add(itemsCol, BorderLayout.CENTER);

            RoundedPanel summary = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
            summary.setPreferredSize(new Dimension(370, 320));
            summary.setBorder(new EmptyBorder(22, 22, 22, 22));

            JLabel sTitle = new JLabel("Order Summary");
            sTitle.setFont(ThemePalette.FONT_H2);
            sTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
            sTitle.setAlignmentX(0f);
            summary.add(sTitle);
            summary.add(Box.createVerticalStrut(16));

            int subtotal = store.getCartSubtotal(user.getUsername());
            int savings = store.getCartSavings(user.getUsername());
            summary.add(createSummaryLine("Bag Items (" + store.getCartCount(user.getUsername()) + ")", ThemePalette.formatInr(subtotal), ThemePalette.TEXT_CHARCOAL));
            summary.add(Box.createVerticalStrut(8));
            if (savings > 0) {
                summary.add(createSummaryLine("Seasonal Savings", "-" + ThemePalette.formatInr(savings), ThemePalette.SEMANTIC_SAGE));
                summary.add(Box.createVerticalStrut(8));
            }
            summary.add(createSummaryLine("Express Atelier Shipping", "COMPLIMENTARY", ThemePalette.SEMANTIC_SAGE));
            summary.add(Box.createVerticalStrut(14));
            summary.add(createSummaryLine("Total Payable", ThemePalette.formatInr(subtotal), ThemePalette.ACCENT_BURGUNDY));
            summary.add(Box.createVerticalStrut(22));

            PrimaryButton checkoutBtn = new PrimaryButton("Proceed to Checkout →");
            checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            checkoutBtn.setAlignmentX(0f);
            checkoutBtn.addActionListener(e -> navigateTo("CHECKOUT"));
            summary.add(checkoutBtn);
            summary.add(Box.createVerticalStrut(10));

            SecondaryButton contBtn = new SecondaryButton("Continue Shopping", ThemePalette.BORDER_BEIGE);
            contBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            contBtn.setAlignmentX(0f);
            contBtn.addActionListener(e -> handleNavAction("SHOP"));
            summary.add(contBtn);

            JPanel summaryHolder = new JPanel(new BorderLayout());
            summaryHolder.setOpaque(false);
            summaryHolder.add(summary, BorderLayout.NORTH);
            layout.add(summaryHolder, BorderLayout.EAST);
            cartPageContent.add(layout);
        }

        cartPageContent.add(Box.createVerticalStrut(28));
        cartPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        cartPageContent.revalidate();
        cartPageContent.repaint();
    }

    private JPanel createSummaryLine(String label, String val, Color valColor) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(0f);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel l = new JLabel(label);
        l.setFont(ThemePalette.FONT_BODY);
        l.setForeground(ThemePalette.TEXT_MUTED);
        l.setBorder(new EmptyBorder(0, 0, 0, 8));
        JLabel v = new JLabel(val);
        v.setFont(ThemePalette.FONT_BODY_BOLD);
        v.setForeground(valColor);
        row.add(l, BorderLayout.CENTER);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    // =========================================================================
    // 5. CHECKOUT & ORDER CONFIRMATION
    // =========================================================================
    private void renderCheckoutPage() {
        checkoutPageContent.removeAll();
        List<CartLine> cart = store.getCart(user.getUsername());
        if (cart.isEmpty()) {
            navigateTo("CART");
            return;
        }

        checkoutPageContent.add(StorefrontWidgets.createSectionHeading(
            "ATELIER CHECKOUT", "Delivery & Confirmation", "Back to Bag", () -> navigateTo("CART")));
        checkoutPageContent.add(Box.createVerticalStrut(16));

        JPanel layout = new JPanel(new BorderLayout(24, 0));
        layout.setOpaque(false);
        layout.setAlignmentX(0f);

        RoundedPanel formCard = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(24, 24, 24, 24));

        StatusToastBanner formError = new StatusToastBanner();
        formError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        formError.setAlignmentX(0f);
        formCard.add(formError);
        formCard.add(Box.createVerticalStrut(10));

        JLabel cSec = new JLabel("RECIPIENT & DELIVERY ADDRESS");
        cSec.setFont(ThemePalette.FONT_LABEL);
        cSec.setForeground(ThemePalette.ACCENT_BURGUNDY);
        cSec.setAlignmentX(0f);
        formCard.add(cSec);
        formCard.add(Box.createVerticalStrut(12));

        ModernField nameField = new ModernField("Full Recipient Name", ModernField.IconType.USER);
        nameField.setText(user.getDisplayUsername());
        ModernField emailField = new ModernField("Confirmation Email", ModernField.IconType.MAIL);
        emailField.setText(user.getUsername().contains("@") ? user.getUsername() : user.getUsername() + "@nexusluxe.com");
        ModernField phoneField = new ModernField("Phone Number", ModernField.IconType.PHONE);
        ModernField addressField = new ModernField("Street Address, Suite / Apt", ModernField.IconType.LOCATION);
        ModernField cityField = new ModernField("City / State", ModernField.IconType.LOCATION);
        ModernField zipField = new ModernField("Postal / ZIP Code", ModernField.IconType.NONE);

        formCard.add(twoColFields(nameField, emailField));
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(twoColFields(phoneField, addressField));
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(twoColFields(cityField, zipField));
        formCard.add(Box.createVerticalStrut(16));

        JLabel pSec = new JLabel("PAYMENT METHOD");
        pSec.setFont(ThemePalette.FONT_LABEL);
        pSec.setForeground(ThemePalette.ACCENT_BURGUNDY);
        pSec.setAlignmentX(0f);
        formCard.add(pSec);
        formCard.add(Box.createVerticalStrut(8));

        JComboBox<String> payBox = createCombo(new String[]{
            "Credit / Debit Card",
            "UPI / Digital Wallet",
            "Cash on Delivery"
        });
        payBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        payBox.setAlignmentX(0f);
        formCard.add(payBox);

        JPanel upiPanel = new JPanel();
        upiPanel.setOpaque(false);
        upiPanel.setLayout(new BoxLayout(upiPanel, BoxLayout.Y_AXIS));
        upiPanel.setAlignmentX(0f);
        upiPanel.setVisible(false);
        upiPanel.add(Box.createVerticalStrut(10));
        ModernField upiIdField = new ModernField("UPI ID (e.g., name@okaxis or 9876543210@ybl)", ModernField.IconType.NONE);
        upiIdField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        upiIdField.setAlignmentX(0f);
        upiPanel.add(upiIdField);
        upiPanel.add(Box.createVerticalStrut(4));
        JLabel upiHint = new JLabel("Instant verification via Google Pay, PhonePe, Paytm & BHIM UPI");
        upiHint.setFont(ThemePalette.FONT_SMALL);
        upiHint.setForeground(ThemePalette.TEXT_MUTED);
        upiHint.setAlignmentX(0f);
        upiPanel.add(upiHint);
        formCard.add(upiPanel);

        payBox.addActionListener(e -> {
            boolean isUpi = "UPI / Digital Wallet".equals(payBox.getSelectedItem());
            upiPanel.setVisible(isUpi);
            if (!isUpi) upiIdField.setErrorState(false);
            formCard.revalidate();
            formCard.repaint();
        });
        layout.add(formCard, BorderLayout.CENTER);

        RoundedPanel summary = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setPreferredSize(new Dimension(390, 465));
        summary.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel sTitle = new JLabel("Order Review");
        sTitle.setFont(ThemePalette.FONT_H2);
        sTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        sTitle.setAlignmentX(0f);
        summary.add(sTitle);
        summary.add(Box.createVerticalStrut(12));

        for (CartLine ci : cart) {
            summary.add(createSummaryLine(
                ci.getQuantity() + "× " + ci.getProduct().getName() + " (" + ci.getSelectedSize() + ")",
                ThemePalette.formatInr(ci.getLineTotal()),
                ThemePalette.TEXT_CHARCOAL
            ));
            summary.add(Box.createVerticalStrut(6));
        }

        summary.add(Box.createVerticalStrut(8));
        final int subtotal = store.getCartSubtotal(user.getUsername());
        final String[] appliedCouponCode = {""};
        final int[] couponDiscount = {0};

        // Admin-Synced Promotional Coupon Input
        JPanel couponBar = new JPanel(new BorderLayout(8, 0));
        couponBar.setOpaque(false);
        couponBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        couponBar.setAlignmentX(0f);
        ModernField couponField = new ModernField("Promo code (e.g., LUXE20)", ModernField.IconType.NONE);
        if (prefilledCouponCode != null && !prefilledCouponCode.isEmpty()) {
            couponField.setText(prefilledCouponCode);
        }
        SecondaryButton applyCouponBtn = new SecondaryButton("Apply", ThemePalette.ACCENT_BURGUNDY);
        couponBar.add(couponField, BorderLayout.CENTER);
        couponBar.add(applyCouponBtn, BorderLayout.EAST);
        summary.add(couponBar);
        summary.add(Box.createVerticalStrut(4));

        JLabel couponMsgLbl = new JLabel(" ");
        couponMsgLbl.setFont(ThemePalette.FONT_SMALL);
        couponMsgLbl.setForeground(ThemePalette.TEXT_MUTED);
        couponMsgLbl.setAlignmentX(0f);
        summary.add(couponMsgLbl);
        summary.add(Box.createVerticalStrut(6));

        summary.add(createSummaryLine("Atelier Delivery", "FREE", ThemePalette.SEMANTIC_SAGE));
        summary.add(Box.createVerticalStrut(6));

        JPanel discLine = new JPanel(new BorderLayout());
        discLine.setOpaque(false);
        discLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        discLine.setAlignmentX(0f);
        JLabel discKeyLbl = new JLabel("Promo Savings");
        discKeyLbl.setFont(ThemePalette.FONT_SMALL);
        discKeyLbl.setForeground(ThemePalette.TEXT_MUTED);
        JLabel discValLbl = new JLabel(ThemePalette.formatInr(0));
        discValLbl.setFont(ThemePalette.FONT_BODY_BOLD);
        discValLbl.setForeground(ThemePalette.SEMANTIC_SAGE);
        discLine.add(discKeyLbl, BorderLayout.WEST);
        discLine.add(discValLbl, BorderLayout.EAST);
        summary.add(discLine);
        summary.add(Box.createVerticalStrut(6));

        JPanel totLine = new JPanel(new BorderLayout());
        totLine.setOpaque(false);
        totLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        totLine.setAlignmentX(0f);
        JLabel totKeyLbl = new JLabel("Total Payable");
        totKeyLbl.setFont(ThemePalette.FONT_BODY_BOLD);
        totKeyLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
        JLabel totValLbl = new JLabel(ThemePalette.formatInr(subtotal));
        totValLbl.setFont(ThemePalette.FONT_BODY_BOLD);
        totValLbl.setForeground(ThemePalette.ACCENT_BURGUNDY);
        totLine.add(totKeyLbl, BorderLayout.WEST);
        totLine.add(totValLbl, BorderLayout.EAST);
        summary.add(totLine);
        summary.add(Box.createVerticalStrut(16));

        applyCouponBtn.addActionListener(e -> {
            UiMockStore.CouponValidationResult res = store.validateCoupon(couponField.getText(), subtotal);
            if (res.valid) {
                appliedCouponCode[0] = res.coupon.getCode();
                couponDiscount[0] = res.discountAmount;
                couponMsgLbl.setForeground(ThemePalette.SEMANTIC_SAGE);
                couponMsgLbl.setText(res.message);
                discValLbl.setText("-" + ThemePalette.formatInr(res.discountAmount));
                totValLbl.setText(ThemePalette.formatInr(Math.max(1, subtotal - res.discountAmount)));
            } else {
                appliedCouponCode[0] = "";
                couponDiscount[0] = 0;
                couponMsgLbl.setForeground(ThemePalette.SEMANTIC_CRIMSON);
                couponMsgLbl.setText(res.message);
                discValLbl.setText(ThemePalette.formatInr(0));
                totValLbl.setText(ThemePalette.formatInr(subtotal));
            }
        });

        PrimaryButton confirmBtn = new PrimaryButton("Place Order");
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        confirmBtn.setAlignmentX(0f);
        confirmBtn.addActionListener(e -> {
            String rec = nameField.getText().trim();
            String em = emailField.getText().trim();
            String addr = addressField.getText().trim();
            String city = cityField.getText().trim();
            String zip = zipField.getText().trim();

            if (rec.isEmpty() || em.isEmpty() || addr.isEmpty() || city.isEmpty() || zip.isEmpty()) {
                nameField.setErrorState(rec.isEmpty());
                emailField.setErrorState(em.isEmpty());
                addressField.setErrorState(addr.isEmpty());
                cityField.setErrorState(city.isEmpty());
                zipField.setErrorState(zip.isEmpty());
                formError.showMessage("Please complete all required recipient and delivery address fields.", StatusToastBanner.Type.ERROR);
                return;
            }
            if (!em.contains("@") || !em.contains(".")) {
                emailField.setErrorState(true);
                formError.showMessage("Please enter a valid confirmation email address.", StatusToastBanner.Type.ERROR);
                return;
            }
            String selectedPayment = (String) payBox.getSelectedItem();
            if ("UPI / Digital Wallet".equals(selectedPayment)) {
                String upiId = upiIdField.getText().trim();
                if (!upiId.matches("^[a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+$")) {
                    upiIdField.setErrorState(true);
                    formError.showMessage("Please enter a valid UPI ID (e.g., name@okaxis).", StatusToastBanner.Type.ERROR);
                    return;
                }
                upiIdField.setErrorState(false);
                selectedPayment = "UPI (" + upiId + ")";
            }

            lastPlacedOrder = store.submitPreviewOrder(
                user.getUsername(), rec, addr, city, zip, selectedPayment, appliedCouponCode[0]
            );
            refreshNavBadges();
            navigateTo("ORDER_SUCCESS");
        });
        summary.add(confirmBtn);

        JPanel sHolder = new JPanel(new BorderLayout());
        sHolder.setOpaque(false);
        sHolder.add(summary, BorderLayout.NORTH);
        layout.add(sHolder, BorderLayout.EAST);

        checkoutPageContent.add(layout);
        checkoutPageContent.revalidate();
        checkoutPageContent.repaint();
    }

    private JPanel twoColFields(ModernField f1, ModernField f2) {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.setAlignmentX(0f);
        row.add(f1);
        row.add(f2);
        return row;
    }

    private void renderOrderSuccessPage() {
        orderSuccessContent.removeAll();
        OrderPreview order = lastPlacedOrder;

        RoundedPanel card = new RoundedPanel(20, ThemePalette.CARD_WHITE, ThemePalette.SEMANTIC_SAGE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(34, 38, 34, 38));
        card.setMaximumSize(new Dimension(820, 520));
        card.setAlignmentX(0.5f);

        JLabel check = StorefrontWidgets.createTagLabel("ORDER CONFIRMED", ThemePalette.SEMANTIC_SAGE, Color.WHITE);
        check.setAlignmentX(0f);
        card.add(check);
        card.add(Box.createVerticalStrut(12));

        JLabel title = new JLabel(order != null ? "Thank You! Order #" + order.getOrderNumber() + " Placed" : "Order Confirmed");
        title.setFont(ThemePalette.FONT_H1);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        title.setAlignmentX(0f);
        card.add(title);
        card.add(Box.createVerticalStrut(8));

        if (order != null) {
            JLabel info = new JLabel("Delivering to " + order.getRecipientName() + " • " + order.getStreetAddress() + ", " + order.getCity() + " " + order.getPostalCode());
            info.setFont(ThemePalette.FONT_BODY);
            info.setForeground(ThemePalette.TEXT_MUTED);
            info.setAlignmentX(0f);
            card.add(info);
            card.add(Box.createVerticalStrut(18));

            for (OrderLinePreview line : order.getItems()) {
                card.add(createSummaryLine(
                    line.getQuantity() + "× " + line.getProductName() + " (" + line.getSize() + ", " + line.getColor() + ")",
                    ThemePalette.formatInr(line.getLineTotal()),
                    ThemePalette.TEXT_CHARCOAL
                ));
                card.add(Box.createVerticalStrut(6));
            }
            card.add(Box.createVerticalStrut(10));
            card.add(createSummaryLine("Total (" + order.getPaymentMethod() + ")", ThemePalette.formatInr(order.getTotalAmount()), ThemePalette.ACCENT_BURGUNDY));
        }

        card.add(Box.createVerticalStrut(24));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(0f);
        PrimaryButton viewOrders = new PrimaryButton("View Order History");
        viewOrders.addActionListener(e -> navigateTo("ORDERS"));
        SecondaryButton cont = new SecondaryButton("Continue Shopping", ThemePalette.BORDER_BEIGE);
        cont.addActionListener(e -> handleNavAction("HOME"));
        btns.add(viewOrders);
        btns.add(cont);
        card.add(btns);

        orderSuccessContent.add(Box.createVerticalStrut(20));
        orderSuccessContent.add(card);
        orderSuccessContent.revalidate();
        orderSuccessContent.repaint();
    }

    // =========================================================================
    // 6. WISHLIST, ORDERS & CUSTOMER PROFILE
    // =========================================================================
    private void renderWishlistPage() {
        wishlistPageContent.removeAll();
        wishlistPageContent.add(StorefrontWidgets.createSectionHeading(
            "SAVED WARDROBE", "My Wishlist", "Explore Fashion", () -> handleNavAction("SHOP")));
        wishlistPageContent.add(Box.createVerticalStrut(14));

        List<ProductItem> saved = store.getWishlistProducts(user.getUsername());
        if (saved.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setAlignmentX(0f);
            empty.setBorder(new EmptyBorder(40, 30, 40, 30));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

            JLabel t = new JLabel("No items saved in your wishlist yet");
            t.setFont(ThemePalette.FONT_H2);
            t.setForeground(ThemePalette.TEXT_CHARCOAL);
            t.setAlignmentX(0.5f);
            empty.add(t);
            empty.add(Box.createVerticalStrut(12));

            PrimaryButton go = new PrimaryButton("Browse Women's & Men's");
            go.setAlignmentX(0.5f);
            go.addActionListener(e -> handleNavAction("WOMEN"));
            empty.add(go);
            wishlistPageContent.add(empty);
        } else {
            JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
            grid.setOpaque(false);
            grid.setAlignmentX(0f);
            for (ProductItem p : saved) {
                grid.add(StorefrontWidgets.createProductCard(p, true, cardListener()));
            }
            wishlistPageContent.add(grid);
        }
        wishlistPageContent.add(Box.createVerticalStrut(28));
        wishlistPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        wishlistPageContent.revalidate();
        wishlistPageContent.repaint();
    }

    private void renderOrdersPage() {
        ordersPageContent.removeAll();
        ordersPageContent.add(StorefrontWidgets.createSectionHeading(
            "ORDER HISTORY", "My Orders & Tracking", "Shop More", () -> handleNavAction("SHOP")));
        ordersPageContent.add(Box.createVerticalStrut(16));

        List<OrderPreview> myOrders = store.getOrdersForCustomer(user.getUsername());
        if (myOrders.isEmpty()) {
            myOrders = store.getAllSampleOrders();
        }
        for (OrderPreview o : myOrders) {
            RoundedPanel card = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setAlignmentX(0f);
            card.setBorder(new EmptyBorder(18, 22, 18, 22));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.setAlignmentX(0f);
            top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            JLabel id = new JLabel("Order #" + o.getOrderNumber() + "  •  " + o.getCreatedAt());
            id.setFont(ThemePalette.FONT_CARD_TITLE);
            id.setForeground(ThemePalette.TEXT_CHARCOAL);
            String stUpper = o.getStatus() == null ? "CONFIRMED" : o.getStatus().toUpperCase();
            Color stBg = ThemePalette.ACCENT_ROSE;
            Color stFg = ThemePalette.TEXT_CHARCOAL;
            if (stUpper.contains("DELIVER") || stUpper.contains("CONFIRM")) {
                stBg = ThemePalette.SEMANTIC_SAGE;
                stFg = Color.WHITE;
            } else if (stUpper.contains("CANCEL")) {
                stBg = ThemePalette.SEMANTIC_CRIMSON;
                stFg = Color.WHITE;
            } else if (stUpper.contains("SHIP")) {
                stBg = ThemePalette.ACCENT_BURGUNDY;
                stFg = Color.WHITE;
            }
            JLabel st = StorefrontWidgets.createTagLabel(o.getStatus() + " • " + o.getPaymentStatus(), stBg, stFg);
            top.add(id, BorderLayout.WEST);
            top.add(st, BorderLayout.EAST);
            card.add(top);
            card.add(Box.createVerticalStrut(8));

            for (OrderLinePreview line : o.getItems()) {
                JLabel ln = new JLabel("•  " + line.getQuantity() + "× " + line.getProductName()
                    + " (" + line.getSize() + ", " + line.getColor() + ") — " + ThemePalette.formatInr(line.getLineTotal()));
                ln.setFont(ThemePalette.FONT_SMALL);
                ln.setForeground(ThemePalette.TEXT_MUTED);
                ln.setAlignmentX(0f);
                card.add(ln);
            }
            card.add(Box.createVerticalStrut(8));
            JLabel tot = new JLabel("Total: " + ThemePalette.formatInr(o.getTotalAmount()) + "  •  Ship to: " + o.getStreetAddress() + ", " + o.getCity());
            tot.setFont(ThemePalette.FONT_BODY_BOLD);
            tot.setForeground(ThemePalette.ACCENT_BURGUNDY);
            tot.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
            tot.setAlignmentX(0f);
            card.add(tot);

            ordersPageContent.add(card);
            ordersPageContent.add(Box.createVerticalStrut(12));
        }

        ordersPageContent.add(Box.createVerticalStrut(20));
        ordersPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        ordersPageContent.revalidate();
        ordersPageContent.repaint();
    }

    private void renderProfilePage() {
        profilePageContent.removeAll();
        profilePageContent.add(StorefrontWidgets.createSectionHeading(
            "MEMBER PROFILE", "My Account & Style Tier", "Sign Out", () -> {
                new LoginFrame().setVisible(true);
                dispose();
            }));
        profilePageContent.add(Box.createVerticalStrut(16));

        RoundedPanel card = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 28, 24, 28));
        card.setMaximumSize(new Dimension(700, 270));
        card.setAlignmentX(0f);

        card.add(createSummaryLine("Customer Username", user.getDisplayUsername(), ThemePalette.TEXT_CHARCOAL));
        card.add(Box.createVerticalStrut(10));
        card.add(createSummaryLine("Account Role", user.getRole(), ThemePalette.ACCENT_BURGUNDY));
        card.add(Box.createVerticalStrut(10));
        card.add(createSummaryLine("Customer ID", "#" + user.getUserId(), ThemePalette.TEXT_CHARCOAL));
        card.add(Box.createVerticalStrut(10));
        card.add(createSummaryLine("Membership Status", "NEXUS LUXE Atelier Member", ThemePalette.SEMANTIC_SAGE));
        card.add(Box.createVerticalStrut(18));

        JPanel quick = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        quick.setOpaque(false);
        quick.setAlignmentX(0f);
        PrimaryButton ordBtn = new PrimaryButton("View My Orders");
        ordBtn.addActionListener(e -> navigateTo("ORDERS"));
        SecondaryButton wishBtn = new SecondaryButton("View Saved Wishlist", ThemePalette.BORDER_BEIGE);
        wishBtn.addActionListener(e -> navigateTo("WISHLIST"));
        quick.add(ordBtn);
        quick.add(wishBtn);
        card.add(quick);

        profilePageContent.add(card);
        profilePageContent.add(Box.createVerticalStrut(28));
        profilePageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        profilePageContent.revalidate();
        profilePageContent.repaint();
    }

    // =========================================================================
    // 7. CATEGORIES, OFFERS & DISCOUNTS, AND CONTACT US PAGES
    // =========================================================================
    private void renderCategoriesPage() {
        categoriesPageContent.removeAll();
        categoriesPageContent.add(StorefrontWidgets.createSectionHeading(
            "CURATED COLLECTIONS", "Browse by Fashion Category", "View All 87 Products", () -> handleNavAction("SHOP")));
        categoriesPageContent.add(Box.createVerticalStrut(14));

        String[][] catCards = {
            {"Men's Fashion",       "Tailored blazers, suits, shirts & modern menswear staples.",       "/images/men/nxm_201_blazer.jpg"},
            {"Women's Fashion",     "Mulberry silk dresses, co-ord sets & contemporary womenswear.",   "/images/women/nxw_101_dress.jpg"},
            {"Shirts & T-Shirts",   "Egyptian cotton formal shirts, Normandy linen & Supima tees.",    "/images/men/nxm_203_formal_shirt.jpg"},
            {"Dresses & Kurtis",    "Bias-cut evening dresses, wrap silhouettes & Chanderi kurtis.",   "/images/women/nxw_118_festive_kurta.jpg"},
            {"Jeans & Trousers",    "Japanese selvedge denim, tailored wool trousers & chinos.",     "/images/men/nxm_209_jeans.jpg"},
            {"Jackets & Hoodies",   "Lambskin moto jackets, cashmere coats & heavyweight hoodies.",    "/images/men/nxm_215_leather_jacket.jpg"},
            {"Shoes & Sneakers",    "Nappa leather sneakers, suede heels, Oxfords & ankle boots.",     "/images/footwear/nxf_302_sneakers.jpg"},
            {"Handbags",            "Italian pebbled leather totes, quilted crossbodies & satchels.",  "/images/accessories/nxa_408_crossbody.jpg"},
            {"Watches",             "Sapphire-crystal chronographs & minimalist dress timepieces.",    "/images/accessories/nxa_409_chronograph.jpg"},
            {"Sunglasses",          "Mazzucchelli bio-acetate & titanium polarized UV400 eyewear.",    "/images/accessories/nxa_403_sunglasses.jpg"},
            {"Fashion Accessories", "Fine pearl jewelry, mulberry silk scarves, belts & fragrances.",   "/images/accessories/nxa_404_jewelry.jpg"},
            {"Traditional Wear",    "Handwoven Banarasi silk sarees, Nehru sets & festive kurtas.",    "/images/women/nxw_102_saree.jpg"}
        };

        List<ProductItem> allProducts = store.getSampleProducts();
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        grid.setOpaque(false);
        grid.setAlignmentX(0f);

        for (String[] c : catCards) {
            final String catName = c[0];
            int count = 0;
            for (ProductItem p : allProducts) {
                if (p.matchesSubcategory(catName)) count++;
            }

            RoundedPanel card = new RoundedPanel(16, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
            card.enableHoverBorder(ThemePalette.ACCENT_BURGUNDY);
            card.setLayout(new BorderLayout(0, 10));
            card.setPreferredSize(new Dimension(280, 342));
            card.setBorder(new EmptyBorder(12, 12, 14, 12));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            ProductArtworkPanel photo = ProductArtworkPanel.forBanner(c[2], 12, false);
            photo.setPreferredSize(new Dimension(256, 170));
            card.add(photo, BorderLayout.NORTH);

            JPanel body = new JPanel();
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

            JLabel pill = StorefrontWidgets.createTagLabel(count + " STYLES", ThemePalette.BG_CREAM, ThemePalette.ACCENT_BURGUNDY);
            pill.setAlignmentX(0f);
            body.add(pill);
            body.add(Box.createVerticalStrut(6));

            JLabel title = new JLabel(catName);
            title.setFont(ThemePalette.FONT_CARD_TITLE);
            title.setForeground(ThemePalette.TEXT_CHARCOAL);
            title.setAlignmentX(0f);
            body.add(title);
            body.add(Box.createVerticalStrut(4));

            JLabel desc = new JLabel("<html><body style='width:235px;'>" + c[1] + "</body></html>");
            desc.setFont(ThemePalette.FONT_SMALL);
            desc.setForeground(ThemePalette.TEXT_MUTED);
            desc.setAlignmentX(0f);
            body.add(desc);
            card.add(body, BorderLayout.CENTER);

            PrimaryButton explore = new PrimaryButton("Explore " + catName + " →");
            explore.setFont(ThemePalette.FONT_SMALL);
            Runnable openCat = () -> {
                activeDepartment = "ALL";
                selectedSubcategory = catName;
                newArrivalsOnly = false;
                trendingOnly = false;
                navigateTo("COLLECTION");
            };
            explore.addActionListener(e -> openCat.run());
            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { openCat.run(); }
            });
            card.add(explore, BorderLayout.SOUTH);
            grid.add(card);
        }

        categoriesPageContent.add(grid);
        categoriesPageContent.add(Box.createVerticalStrut(28));
        categoriesPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        categoriesPageContent.revalidate();
        categoriesPageContent.repaint();
    }

    private void renderOffersPage() {
        offersPageContent.removeAll();
        offersPageContent.add(StorefrontWidgets.createSectionHeading(
            "ATELIER PRIVILEGES", "Offers & Seasonal Discounts", "Shop All Deals", () -> {
                activeDepartment = "ALL";
                selectedSubcategory = "All";
                saleOnly = true;
                navigateTo("COLLECTION");
            }));
        offersPageContent.add(Box.createVerticalStrut(12));

        // Active Coupon Cards Row
        JPanel couponGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 14));
        couponGrid.setOpaque(false);
        couponGrid.setAlignmentX(0f);

        for (UiMockStore.CouponRecord c : store.getCoupons()) {
            if (!c.isActive() || c.isExpired()) continue;
            RoundedPanel card = new RoundedPanel(16, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
            card.setLeftAccent(ThemePalette.ACCENT_BURGUNDY);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setPreferredSize(new Dimension(300, 165));
            card.setBorder(new EmptyBorder(16, 18, 16, 18));

            String offerVal = "PERCENT".equalsIgnoreCase(c.getDiscountType())
                ? c.getDiscountValue() + "% OFF"
                : ThemePalette.formatInr(c.getDiscountValue()) + " OFF";
            JLabel badge = StorefrontWidgets.createTagLabel(offerVal, ThemePalette.ACCENT_BURGUNDY, Color.WHITE);
            badge.setAlignmentX(0f);
            card.add(badge);
            card.add(Box.createVerticalStrut(10));

            JLabel codeLbl = new JLabel("Code: " + c.getCode());
            codeLbl.setFont(ThemePalette.FONT_H2);
            codeLbl.setForeground(ThemePalette.TEXT_CHARCOAL);
            codeLbl.setAlignmentX(0f);
            card.add(codeLbl);
            card.add(Box.createVerticalStrut(4));

            JLabel minLbl = new JLabel("Min. bag value: " + ThemePalette.formatInr(c.getMinPurchaseAmount()) + "  •  Valid till " + c.getExpiryDate());
            minLbl.setFont(ThemePalette.FONT_SMALL);
            minLbl.setForeground(ThemePalette.TEXT_MUTED);
            minLbl.setAlignmentX(0f);
            card.add(minLbl);
            card.add(Box.createVerticalGlue());

            SecondaryButton useBtn = new SecondaryButton("Use Code at Checkout", ThemePalette.ACCENT_BURGUNDY);
            useBtn.setForeground(ThemePalette.ACCENT_BURGUNDY);
            useBtn.setAlignmentX(0f);
            useBtn.addActionListener(e -> {
                prefilledCouponCode = c.getCode();
                showToast("Promo code " + c.getCode() + " ready for your Checkout!", StatusToastBanner.Type.SUCCESS);
                if (!store.getCart(user.getUsername()).isEmpty()) {
                    navigateTo("CHECKOUT");
                }
            });
            card.add(useBtn);
            couponGrid.add(card);
        }
        offersPageContent.add(couponGrid);
        offersPageContent.add(Box.createVerticalStrut(24));

        offersPageContent.add(StorefrontWidgets.createSectionHeading(
            "MARKDOWN EDIT", "Discounted Fashion (All Under ₹5,000)", "View Full Catalog", () -> handleNavAction("SHOP")));
        offersPageContent.add(Box.createVerticalStrut(12));

        JPanel dealsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        dealsGrid.setOpaque(false);
        dealsGrid.setAlignmentX(0f);
        int shown = 0;
        for (ProductItem p : store.getSampleProducts()) {
            if (p.hasDiscount() && shown < 24) {
                dealsGrid.add(StorefrontWidgets.createProductCard(
                    p, store.isInWishlist(user.getUsername(), p.getSku()), cardListener()));
                shown++;
            }
        }
        offersPageContent.add(dealsGrid);
        offersPageContent.add(Box.createVerticalStrut(28));
        offersPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        offersPageContent.revalidate();
        offersPageContent.repaint();
    }

    private void renderContactPage() {
        contactPageContent.removeAll();
        contactPageContent.add(StorefrontWidgets.createSectionHeading(
            "CLIENT CONCIERGE", "Contact Us & Styling Desk", "Back to Home", () -> handleNavAction("HOME")));
        contactPageContent.add(Box.createVerticalStrut(14));

        UiMockStore.StoreSettings cfg = store.getStoreSettings();
        JPanel split = new JPanel(new GridLayout(1, 2, 20, 0));
        split.setOpaque(false);
        split.setAlignmentX(0f);
        split.setMaximumSize(new Dimension(Integer.MAX_VALUE, 390));

        // Left: Boutique Info Card
        RoundedPanel infoCard = new RoundedPanel(18, ThemePalette.BG_CREAM, ThemePalette.BORDER_BEIGE);
        infoCard.setLeftAccent(ThemePalette.ACCENT_BURGUNDY);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBorder(new EmptyBorder(24, 26, 24, 26));

        JLabel eye = new JLabel("FLAGSHIP ATELIER");
        eye.setFont(ThemePalette.FONT_BADGE);
        eye.setForeground(ThemePalette.ACCENT_BURGUNDY);
        eye.setAlignmentX(0f);
        infoCard.add(eye);
        infoCard.add(Box.createVerticalStrut(6));

        JLabel title = new JLabel(cfg.getStoreName() + " Private Client Desk");
        title.setFont(ThemePalette.FONT_H2);
        title.setForeground(ThemePalette.TEXT_CHARCOAL);
        title.setAlignmentX(0f);
        infoCard.add(title);
        infoCard.add(Box.createVerticalStrut(14));

        infoCard.add(createSummaryLine("Email", cfg.getContactEmail(), ThemePalette.TEXT_CHARCOAL));
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(createSummaryLine("Phone", cfg.getContactPhone(), ThemePalette.TEXT_CHARCOAL));
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(createSummaryLine("Address", "Bandra Kurla Complex, Mumbai", ThemePalette.TEXT_CHARCOAL));
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(createSummaryLine("Hours", "Mon–Sun • 10 AM – 9 PM IST", ThemePalette.SEMANTIC_SAGE));
        infoCard.add(Box.createVerticalGlue());

        JLabel note = new JLabel("<html><body style='width:310px;'>Need sizing guidance, festive styling, or order assistance? Reach our client advisors anytime.</body></html>");
        note.setFont(ThemePalette.FONT_SMALL);
        note.setForeground(ThemePalette.TEXT_MUTED);
        note.setAlignmentX(0f);
        infoCard.add(note);
        split.add(infoCard);

        // Right: Inquiry Form Card
        RoundedPanel formCard = new RoundedPanel(18, ThemePalette.CARD_WHITE, ThemePalette.BORDER_BEIGE);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(24, 26, 24, 26));

        JLabel fTitle = new JLabel("Send a Concierge Message");
        fTitle.setFont(ThemePalette.FONT_H2);
        fTitle.setForeground(ThemePalette.TEXT_CHARCOAL);
        fTitle.setAlignmentX(0f);
        formCard.add(fTitle);
        formCard.add(Box.createVerticalStrut(12));

        ModernField nameF = new ModernField("Your Name", ModernField.IconType.USER);
        nameF.setText(user.getUsername());
        nameF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameF.setAlignmentX(0f);

        ModernField emailF = new ModernField("Your Email Address", ModernField.IconType.MAIL);
        emailF.setText(user.getUsername().contains("@") ? user.getUsername() : user.getUsername() + "@nexusluxe.in");
        emailF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailF.setAlignmentX(0f);

        JComboBox<String> topicBox = createCombo(new String[]{
            "Styling & Sizing Assistance", "Order & Delivery Tracking", "Returns & Exchanges", "Feedback & Partnerships"
        });
        topicBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        topicBox.setAlignmentX(0f);

        JTextArea msgArea = new JTextArea(4, 30);
        msgArea.setFont(ThemePalette.FONT_SMALL);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_BEIGE, 1));
        JScrollPane msgSp = new JScrollPane(msgArea);
        msgSp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        msgSp.setAlignmentX(0f);

        formCard.add(nameF);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(emailF);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(topicBox);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(msgSp);
        formCard.add(Box.createVerticalStrut(14));

        PrimaryButton sendBtn = new PrimaryButton("Send Inquiry to Concierge");
        sendBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        sendBtn.setAlignmentX(0f);
        sendBtn.addActionListener(e -> {
            String em = emailF.getText().trim();
            String msg = msgArea.getText().trim();
            if (nameF.getText().trim().isEmpty() || !em.contains("@") || msg.isEmpty()) {
                showToast("Please provide your name, a valid email, and your message.", StatusToastBanner.Type.ERROR);
                return;
            }
            msgArea.setText("");
            showToast("Thank you! Your inquiry (" + topicBox.getSelectedItem() + ") was sent to NEXUS LUXE Concierge.", StatusToastBanner.Type.SUCCESS);
        });
        formCard.add(sendBtn);
        split.add(formCard);

        contactPageContent.add(split);
        contactPageContent.add(Box.createVerticalStrut(28));
        contactPageContent.add(StorefrontWidgets.createFooter(this::handleNavAction));
        contactPageContent.revalidate();
        contactPageContent.repaint();
    }

    /**
     * Left-sidebar navigation item styled to match AdminDashboard with custom crisp vector icons.
     */
    private static class SidebarNavButton extends JButton {
        private final String iconKey;
        private boolean active = false;
        private boolean hovered = false;
        private boolean danger = false;

        SidebarNavButton(String iconKey, String label) {
            super(label);
            this.iconKey = iconKey;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(208, 40));
            setMaximumSize(new Dimension(208, 40));
            setBorder(new EmptyBorder(8, 38, 8, 12));
            setForeground(ThemePalette.TEXT_CHARCOAL);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setDangerStyle(boolean danger) {
            this.danger = danger;
            setForeground(danger ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.TEXT_CHARCOAL);
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : (danger ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.TEXT_CHARCOAL));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(ThemePalette.ACCENT_BURGUNDY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            } else if (hovered) {
                g2.setColor(danger ? new Color(0xA9, 0x32, 0x45, 28) : new Color(0xD9, 0xA5, 0xA5, 95));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            }

            Color ic = active ? Color.WHITE : (danger ? ThemePalette.SEMANTIC_CRIMSON : ThemePalette.ACCENT_BURGUNDY);
            g2.setColor(ic);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int ix = 14;
            int iy = (getHeight() - 14) / 2;
            switch (iconKey) {
                case "HOME":
                    g2.drawLine(ix + 1, iy + 6, ix + 7, iy + 1);
                    g2.drawLine(ix + 7, iy + 1, ix + 13, iy + 6);
                    g2.drawRect(ix + 3, iy + 6, 8, 7);
                    break;
                case "SHOP":
                    g2.drawRoundRect(ix + 1, iy + 4, 12, 9, 3, 3);
                    g2.drawArc(ix + 4, iy, 6, 7, 0, 180);
                    break;
                case "CATEGORIES":
                    g2.fillRoundRect(ix, iy, 6, 6, 2, 2);
                    g2.fillRoundRect(ix + 8, iy, 6, 6, 2, 2);
                    g2.fillRoundRect(ix, iy + 8, 6, 6, 2, 2);
                    g2.fillRoundRect(ix + 8, iy + 8, 6, 6, 2, 2);
                    break;
                case "CART":
                    g2.drawLine(ix, iy + 2, ix + 3, iy + 2);
                    g2.drawLine(ix + 3, iy + 2, ix + 5, iy + 9);
                    g2.drawLine(ix + 5, iy + 9, ix + 12, iy + 9);
                    g2.drawLine(ix + 4, iy + 4, ix + 13, iy + 4);
                    g2.drawLine(ix + 13, iy + 4, ix + 12, iy + 9);
                    g2.fillOval(ix + 5, iy + 11, 2, 2);
                    g2.fillOval(ix + 10, iy + 11, 2, 2);
                    break;
                case "WISHLIST":
                    g2.drawOval(ix + 1, iy + 2, 6, 6);
                    g2.drawOval(ix + 7, iy + 2, 6, 6);
                    g2.drawLine(ix + 2, iy + 7, ix + 7, iy + 13);
                    g2.drawLine(ix + 12, iy + 7, ix + 7, iy + 13);
                    break;
                case "ORDERS":
                    g2.drawRoundRect(ix + 2, iy + 1, 10, 12, 2, 2);
                    g2.drawLine(ix + 4, iy + 5, ix + 10, iy + 5);
                    g2.drawLine(ix + 4, iy + 9, ix + 8, iy + 9);
                    break;
                case "PROFILE":
                    g2.drawOval(ix + 4, iy + 1, 6, 6);
                    g2.drawArc(ix + 1, iy + 8, 12, 8, 0, 180);
                    break;
                case "OFFERS":
                    g2.drawLine(ix + 2, iy + 12, ix + 12, iy + 2);
                    g2.drawOval(ix + 2, iy + 2, 4, 4);
                    g2.drawOval(ix + 8, iy + 8, 4, 4);
                    break;
                case "CONTACT":
                    g2.drawRoundRect(ix + 1, iy + 2, 12, 10, 2, 2);
                    g2.drawLine(ix + 1, iy + 3, ix + 7, iy + 8);
                    g2.drawLine(ix + 13, iy + 3, ix + 7, iy + 8);
                    break;
                default: // LOGOUT
                    g2.drawLine(ix + 2, iy + 2, ix + 2, iy + 12);
                    g2.drawLine(ix + 2, iy + 7, ix + 13, iy + 7);
                    g2.drawLine(ix + 10, iy + 4, ix + 13, iy + 7);
                    g2.drawLine(ix + 10, iy + 10, ix + 13, iy + 7);
                    break;
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
