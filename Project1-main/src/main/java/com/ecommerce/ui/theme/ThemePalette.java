package com.ecommerce.ui.theme;

import com.ecommerce.util.CurrencyUtil;

import java.awt.Color;
import java.awt.Font;
import java.util.Locale;

/**
 * Centralized NEXUS LUXE Fashion Theme Tokens.
 * Palette: Warm Ivory, Soft Cream, Dusty Rose, Deep Burgundy, Charcoal, Muted Grey, Pure White, Light Beige.
 */
public final class ThemePalette {

    private ThemePalette() {}

    // Primary Fashion Color Palette
    public static final Color BG_IVORY        = new Color(0xF8, 0xF3, 0xED); // Main Background #F8F3ED
    public static final Color BG_CREAM        = new Color(0xF1, 0xE8, 0xDF); // Secondary Background #F1E8DF
    public static final Color ACCENT_ROSE     = new Color(0xD9, 0xA5, 0xA5); // Primary Accent / Hover #D9A5A5
    public static final Color ACCENT_BURGUNDY = new Color(0x70, 0x2D, 0x42); // Secondary Accent / Primary CTA #702D42
    public static final Color ACCENT_BURGUNDY_PRESSED = new Color(0x56, 0x20, 0x31);
    public static final Color TEXT_CHARCOAL   = new Color(0x29, 0x23, 0x21); // Main Text #292321
    public static final Color TEXT_MUTED      = new Color(0x81, 0x77, 0x73); // Secondary Text #817773
    public static final Color CARD_WHITE      = new Color(0xFF, 0xFF, 0xFF); // Product Cards #FFFFFF
    public static final Color BORDER_BEIGE    = new Color(0xE5, 0xD8, 0xCF); // Borders #E5D8CF

    // Subtle Editorial Semantic Colors (no neon)
    public static final Color SEMANTIC_SAGE   = new Color(0x2E, 0x6F, 0x52);
    public static final Color SEMANTIC_CRIMSON= new Color(0xA9, 0x32, 0x45);
    public static final Color SEMANTIC_AMBER  = new Color(0x9A, 0x6B, 0x2F);
    public static final Color SHADOW_WARM     = new Color(0x29, 0x23, 0x21, 18);

    // Editorial Fashion Typography
    public static final Font FONT_BRAND       = new Font("Georgia", Font.BOLD, 22);
    public static final Font FONT_HERO        = new Font("Georgia", Font.BOLD, 32);
    public static final Font FONT_H1          = safeRupeeFont(Font.BOLD, 24);
    public static final Font FONT_H2          = safeRupeeFont(Font.BOLD, 18);
    public static final Font FONT_TAGLINE     = new Font("Georgia", Font.ITALIC, 13);
    public static final Font FONT_CARD_TITLE  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL       = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LABEL       = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_BADGE       = new Font("Segoe UI", Font.BOLD, 10);
    public static final Font FONT_PRICE       = new Font("Segoe UI", Font.BOLD, 16);

    public static String formatInr(int amountInr) {
        return CurrencyUtil.formatInr(amountInr);
    }

    public static String formatInrCompact(int amountInr) {
        return CurrencyUtil.formatInrCompact(amountInr);
    }

    public static Font safeRupeeFont(int style, int size) {
        Font preferred = new Font("Georgia", style, size);
        if (preferred.canDisplay('\u20B9')) {
            return preferred;
        }
        return new Font("Segoe UI", style, size);
    }

    public static Color colorForName(String colorName) {
        if (colorName == null) return ACCENT_BURGUNDY;
        String c = colorName.trim().toLowerCase(Locale.ROOT);
        if (c.contains("burgundy") || c.contains("wine") || c.contains("maroon")) return ACCENT_BURGUNDY;
        if (c.contains("rose") || c.contains("blush") || c.contains("pink")) return ACCENT_ROSE;
        if (c.contains("ivory") || c.contains("cream") || c.contains("pearl")) return new Color(0xF2, 0xE9, 0xDC);
        if (c.contains("white")) return new Color(0xFA, 0xFA, 0xF8);
        if (c.contains("charcoal") || c.contains("black") || c.contains("noir") || c.contains("obsidian")) return new Color(0x2C, 0x26, 0x25);
        if (c.contains("camel") || c.contains("tan") || c.contains("cognac") || c.contains("sand")) return new Color(0xC2, 0x95, 0x6E);
        if (c.contains("gold") || c.contains("champagne")) return new Color(0xC7, 0xA3, 0x5B);
        if (c.contains("emerald") || c.contains("sage") || c.contains("olive") || c.contains("forest")) return new Color(0x3D, 0x6B, 0x56);
        if (c.contains("navy") || c.contains("indigo") || c.contains("denim") || c.contains("slate")) return new Color(0x36, 0x49, 0x66);
        if (c.contains("chocolate") || c.contains("espresso") || c.contains("brown")) return new Color(0x5C, 0x3D, 0x31);
        if (c.contains("silver") || c.contains("grey") || c.contains("taupe")) return new Color(0x9E, 0x96, 0x91);
        return ACCENT_BURGUNDY;
    }
}
