package com.cli.core.currency;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 货币服务
 * 提供货币转换和格式化功能
 */
public class CurrencyService {

    private static final double MIN_VALID_FX_RATE = 0.0001;
    private static final double MAX_VALID_FX_RATE = 1_000_000;

    private static final CurrencyState USD = new CurrencyState("USD", 1.0, "$");

    private static final AtomicReference<CurrencyState> active = new AtomicReference<>(USD);

    private CurrencyService() {}

    public record CurrencyState(String code, double rate, String symbol) {}

    public static CurrencyState getCurrency() {
        return active.get();
    }

    public static String getCostColumnHeader() {
        return "Cost (" + active.get().code() + ")";
    }

    public static double convertCost(double costUSD) {
        CurrencyState s = active.get();
        int digits = getFractionDigits(s.code());
        double factor = Math.pow(10, digits);
        return Math.round(costUSD * s.rate() * factor) / factor;
    }

    public static String formatCost(double costUSD) {
        CurrencyState s = active.get();
        double cost = costUSD * s.rate();
        int digits = getFractionDigits(s.code());

        if (digits == 0) return s.symbol() + Math.round(cost);

        if (cost >= 1) return s.symbol() + String.format(Locale.US, "%.2f", cost);
        if (cost >= 0.01) return s.symbol() + String.format(Locale.US, "%.3f", cost);
        return s.symbol() + String.format(Locale.US, "%.4f", cost);
    }

    public static boolean isValidCurrencyCode(String code) {
        try {
            java.util.Currency.getInstance(code);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static int getFractionDigits(String code) {
        try {
            return java.util.Currency.getInstance(code).getDefaultFractionDigits();
        } catch (Exception e) {
            return 2;
        }
    }

    public static void loadCurrency() {
        // 默认使用 USD，不做额外配置
    }

    public static void switchCurrency(String code) {
        if ("USD".equals(code)) {
            active.set(USD);
            return;
        }
        String symbol = resolveSymbol(code);
        active.set(new CurrencyState(code, 1.0, symbol));
    }

    private static String resolveSymbol(String code) {
        try {
            return java.util.Currency.getInstance(code).getSymbol();
        } catch (Exception e) {
            return code;
        }
    }
}
