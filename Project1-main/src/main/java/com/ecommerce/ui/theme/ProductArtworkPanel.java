package com.ecommerce.ui.theme;

import com.ecommerce.ui.customer.UiMockStore.ProductItem;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Renders crisp, cached local fashion photography for product cards, gallery thumbnails,
 * and hero/collection banners using aspect-aware framing with rounded corners.
 */
public class ProductArtworkPanel extends JPanel {
    private static final Map<String, BufferedImage> IMAGE_CACHE = new ConcurrentHashMap<>();

    private final ProductItem product;
    private final int cornerRadius;
    private String imagePath;
    private String activeColorName;
    private boolean bannerMode;
    private boolean darkenForOverlay;

    public ProductArtworkPanel(ProductItem product, int cornerRadius) {
        this.product = product;
        this.cornerRadius = cornerRadius;
        this.imagePath = product != null ? product.getImagePath() : null;
        this.activeColorName = (product != null && !product.getColors().isEmpty()) ? product.getColors().get(0) : "";
        setOpaque(false);
    }

    public ProductArtworkPanel(String resourcePath, int cornerRadius) {
        this.product = null;
        this.cornerRadius = cornerRadius;
        this.imagePath = resourcePath;
        this.activeColorName = "";
        setOpaque(false);
    }

    public static ProductArtworkPanel forBanner(String resourcePath, int cornerRadius, boolean darkenForOverlay) {
        ProductArtworkPanel p = new ProductArtworkPanel(resourcePath, cornerRadius);
        p.bannerMode = true;
        p.darkenForOverlay = darkenForOverlay;
        return p;
    }

    public void setImagePath(String resourcePath) {
        this.imagePath = resourcePath;
        repaint();
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setActiveColorName(String colorName) {
        this.activeColorName = colorName == null ? "" : colorName;
        repaint();
    }

    public void setBannerMode(boolean bannerMode, boolean darkenForOverlay) {
        this.bannerMode = bannerMode;
        this.darkenForOverlay = darkenForOverlay;
        repaint();
    }

    public static BufferedImage loadResourceImage(String resourcePath) {
        if (resourcePath == null || resourcePath.isEmpty()) {
            return null;
        }
        BufferedImage cached = IMAGE_CACHE.get(resourcePath);
        if (cached != null) {
            return cached;
        }
        try {
            File localFile = new File(resourcePath);
            if (localFile.isFile()) {
                BufferedImage img = ImageIO.read(localFile);
                if (img != null) {
                    IMAGE_CACHE.put(resourcePath, img);
                    return img;
                }
            }
            String normalized = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
            try (InputStream is = ProductArtworkPanel.class.getResourceAsStream(normalized)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) {
                        IMAGE_CACHE.put(resourcePath, img);
                        return img;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if (w <= 4 || h <= 4) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        RoundRectangle2D.Double clip = new RoundRectangle2D.Double(0, 0, w, h, cornerRadius, cornerRadius);
        g2.setClip(clip);

        // Studio Soft Cream surface matching photography backdrop
        g2.setColor(new Color(246, 239, 231));
        g2.fillRect(0, 0, w, h);

        BufferedImage img = loadResourceImage(imagePath);
        if (img != null && img.getWidth() > 0 && img.getHeight() > 0) {
            drawPhotoFitted(g2, img, w, h);
        } else {
            drawStudioFallback(g2, w, h);
        }

        if (darkenForOverlay) {
            GradientPaint scrim = new GradientPaint(
                    0, 0, new Color(41, 35, 33, 185),
                    w * 0.72f, 0, new Color(41, 35, 33, 38)
            );
            g2.setPaint(scrim);
            g2.fillRect(0, 0, w, h);
        }

        g2.setClip(null);
        g2.setColor(new Color(229, 216, 207, 210));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.0, h - 1.0, cornerRadius, cornerRadius));
        g2.dispose();
    }

    private void drawPhotoFitted(Graphics2D g2, BufferedImage img, int w, int h) {
        int iw = img.getWidth();
        int ih = img.getHeight();
        double imgAspect = (double) iw / ih;
        double boxAspect = (double) w / h;

        if (bannerMode || imgAspect < 0.88) {
            // Editorial model portraits & wide banners fill the frame edge-to-edge;
            // portrait model crops bias near the top so faces/shoulders remain framed.
            double scale = Math.max((double) w / iw, (double) h / ih);
            int dw = (int) Math.round(iw * scale);
            int dh = (int) Math.round(ih * scale);
            int dx = (w - dw) / 2;
            double topBias = bannerMode ? 0.22 : 0.08;
            int dy = (int) Math.round((h - dh) * topBias);
            g2.drawImage(img, dx, dy, dw, dh, null);
        } else {
            // Square / studio Footwear & Accessories products fit completely inside Soft Cream studio pad
            int pad = Math.max(4, (int) Math.round(Math.min(w, h) * 0.03));
            int availW = Math.max(1, w - 2 * pad);
            int availH = Math.max(1, h - 2 * pad);
            double scale = Math.min((double) availW / iw, (double) availH / ih);
            int dw = (int) Math.round(iw * scale);
            int dh = (int) Math.round(ih * scale);
            if (boxAspect > 0 && dw > 0 && dh > 0) {
                int dx = (w - dw) / 2;
                int dy = (h - dh) / 2;
                g2.drawImage(img, dx, dy, dw, dh, null);
            }
        }
    }

    private void drawStudioFallback(Graphics2D g2, int w, int h) {
        g2.setColor(ThemePalette.BG_CREAM);
        g2.fillRect(0, 0, w, h);
        g2.setColor(ThemePalette.TEXT_MUTED);
        g2.setFont(ThemePalette.FONT_H2);
        String label = product != null ? product.getName() : "NEXUS LUXE";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, Math.max(8, (w - fm.stringWidth(label)) / 2), h / 2);
    }
}
