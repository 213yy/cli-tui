package com.cli.core.util;

import java.text.DecimalFormat;

/**
 * 格式化工具类
 */
public final class FormatUtils {

    private static final DecimalFormat COST_GT1 = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat COST_GT001 = new DecimalFormat("$#,##0.000");
    private static final DecimalFormat COST_DEFAULT = new DecimalFormat("$#,##0.0000");

    private FormatUtils() {}

    public static String formatCost(double cost) {
        if (cost < 0.00005) {
            return "$0";
        }
        if (cost >= 1.0) {
            return COST_GT1.format(cost);
        }
        if (cost >= 0.01) {
            return COST_GT001.format(cost);
        }
        return COST_DEFAULT.format(cost);
    }

    public static String formatPercent(double value) {
        return String.format("%.2f%%", value);
    }

    public static String formatTokens(long tokens) {
        if (tokens < 1000) {
            return String.valueOf(tokens);
        }
        if (tokens < 1_000_000) {
            return String.format("%.2fK", tokens / 1000.0);
        }
        return String.format("%.2fM", tokens / 1_000_000.0);
    }

    /**
     * 格式化数字（带千分位）
     */
    public static String formatNumber(long number) {
        return String.format("%,d", number);
    }

    /**
     * 截断字符串到指定宽度（处理 ANSI 颜色代码）
     */
    public static String truncate(String text, int maxWidth) {
        if (text == null) return "";
        int visibleLen = visibleLength(text);
        if (visibleLen <= maxWidth) return text;

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = 0; i < text.length() && count < maxWidth - 1; i++) {
            char c = text.charAt(i);
            if (c == '\033' && i + 1 < text.length() && text.charAt(i + 1) == '[') {
                sb.append(c);
                sb.append(text.charAt(++i));
                while (i < text.length() && text.charAt(i) != 'm') {
                    sb.append(text.charAt(i));
                    i++;
                }
                if (i < text.length()) {
                    sb.append(text.charAt(i));
                }
            } else {
                sb.append(c);
                count++;
            }
        }
        sb.append("…");
        return sb.toString();
    }

    /**
     * 计算可见字符长度（忽略 ANSI 颜色代码）
     */
    public static int visibleLength(String text) {
        if (text == null) return 0;
        int len = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\033' && i + 1 < text.length() && text.charAt(i + 1) == '[') {
                int j = text.indexOf('m', i);
                if (j > i) i = j;
            } else {
                len++;
            }
        }
        return len;
    }
}
