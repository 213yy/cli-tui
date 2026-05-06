package com.cli.tui.core;

/**
 * ANSI + CJK 感知的字符串工具类
 * 合并4处重复实现（cli-llmfit, cli-codeburn, cli-example, TableComponent）
 * 使用 UnicodeWidth 进行精确的字符宽度计算
 */
public final class AnsiUtils {

    private static final java.util.regex.Pattern ANSI_PATTERN =
        java.util.regex.Pattern.compile("\033\\[[0-9;]*m");

    private AnsiUtils() {}

    // ========== CJK/全角检测（委托给 UnicodeWidth）==========

    /** 判断字符是否为宽字符（CJK/全角等，在终端占2列） */
    public static boolean isWideChar(char ch) {
        return UnicodeWidth.isWideChar(ch);
    }

    // ========== 显示宽度 ==========

    /**
     * 计算字符串的显示宽度（CJK字符计2）
     * ANSI转义序列不计入宽度
     */
    public static int displayWidth(String s) {
        return UnicodeWidth.width(s);
    }

    /**
     * ANSI感知的可见长度（不计ANSI转义，CJK字符仍计1）
     * 此为向后兼容方法，新代码应使用 displayWidth()
     */
    public static int visibleLength(String s) {
        if (s == null) return 0;
        int len = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '\033' && i + 1 < s.length() && s.charAt(i + 1) == '[') {
                int j = s.indexOf('m', i);
                if (j > i) i = j;
            } else {
                len++;
            }
        }
        return len;
    }

    // ========== 去除ANSI ==========

    /** 去除字符串中的ANSI转义序列，返回纯文本 */
    public static String stripAnsi(String s) {
        if (s == null) return "";
        return ANSI_PATTERN.matcher(s).replaceAll("");
    }

    // ========== 截断 ==========

    /**
     * 截断字符串到指定显示宽度（ANSI+CJK感知）
     * 保留ANSI转义序列，按显示宽度截断
     */
    public static String truncateToWidth(String s, int width) {
        if (s == null || width <= 0) return "";
        StringBuilder sb = new StringBuilder();
        int widthAdded = 0;
        for (int i = 0; i < s.length() && widthAdded < width; i++) {
            char ch = s.charAt(i);
            if (ch == '\033' && i + 1 < s.length() && s.charAt(i + 1) == '[') {
                // 保留ANSI序列
                sb.append(ch);
                int j = s.indexOf('m', i);
                if (j > i) {
                    for (int k = i + 1; k <= j; k++) {
                        sb.append(s.charAt(k));
                    }
                    i = j;
                }
            } else {
                int cw = UnicodeWidth.charWidth(ch);
                if (widthAdded + cw > width) break;
                sb.append(ch);
                widthAdded += cw;
            }
        }
        return sb.toString();
    }

    /**
     * 向后兼容截断方法（ANSI感知但CJK不双宽计）
     * 截断到指定长度并填充到 width 列
     */
    public static String truncate(String s, int width) {
        if (s == null || width <= 0) return " ".repeat(width);
        int textLen = visibleLength(s);
        if (textLen >= width) {
            String truncated = truncateToWidth(s, width > 3 ? width - 3 : width);
            return (width > 3) ? truncated + ".." : truncated;
        }
        return s + " ".repeat(Math.max(0, width - textLen));
    }

    // ========== 填充 ==========

    /**
     * 右填充字符串到指定显示宽度（ANSI+CJK感知）
     */
    public static String padRight(String s, int width) {
        if (s == null) s = "";
        int dw = displayWidth(s);
        if (dw >= width) return s;
        return s + " ".repeat(width - dw);
    }

    // ========== 居中 ==========

    /**
     * 居中文本到指定显示宽度（ANSI+CJK感知）
     */
    public static String centerText(String s, int width) {
        if (s == null) s = "";
        int dw = displayWidth(s);
        if (dw >= width) return truncateToWidth(s, width);
        int pad = width - dw;
        return " ".repeat(pad / 2) + s + " ".repeat(pad - pad / 2);
    }
}
