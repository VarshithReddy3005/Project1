package com.ecommerce.util;

import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Properties;

/**
 * Centralized INR currency configuration, formatting, and one-time USD-to-INR conversion.
 * All persisted and runtime monetary amounts in NEXUS LUXE are stored in INR to avoid duplicate conversion.
 */
public final class CurrencyUtil {

    public static final String CURRENCY_CODE = "INR";
    public static final String CURRENCY_SYMBOL = "₹";
    private static final double DEFAULT_USD_TO_INR_RATE = 85.0;
    private static volatile double usdToInrRate = loadConfiguredRate();

    private CurrencyUtil() {}

    private static double loadConfiguredRate() {
        try (InputStream input = CurrencyUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                Properties props = new Properties();
                props.load(input);
                String raw = props.getProperty("currency.usdToInr");
                if (raw != null && !raw.trim().isEmpty()) {
                    double parsed = Double.parseDouble(raw.trim());
                    if (parsed > 0) return parsed;
                }
            }
        } catch (Exception ignored) {
        }
        return DEFAULT_USD_TO_INR_RATE;
    }

    public static double getUsdToInrRate() {
        return usdToInrRate;
    }

    public static void setUsdToInrRate(double rate) {
        if (rate > 0) {
            usdToInrRate = rate;
        }
    }

    /**
     * Converts a legacy USD integer amount to INR using the configured exchange rate.
     * Should only be called once during initial seed or legacy USD migration.
     */
    public static int convertUsdToInr(int usdAmount) {
        if (usdAmount <= 0) return 0;
        return (int) Math.round(usdAmount * usdToInrRate);
    }

    /**
     * Formats an amount already stored in INR using Indian numbering grouping (e.g., ₹24,225).
     */
    public static String formatInr(int amountInr) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.of("en", "IN"));
        return CURRENCY_SYMBOL + nf.format(amountInr);
    }

    /**
     * Compact INR format for chart axes and summary badges (e.g., ₹1.2L, ₹24.5k, ₹850).
     */
    public static String formatInrCompact(int amountInr) {
        if (amountInr >= 100000) {
            return String.format(Locale.US, "%s%.1fL", CURRENCY_SYMBOL, amountInr / 100000.0);
        }
        if (amountInr >= 1000) {
            return String.format(Locale.US, "%s%.1fk", CURRENCY_SYMBOL, amountInr / 1000.0);
        }
        return CURRENCY_SYMBOL + amountInr;
    }
}
