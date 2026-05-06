package com.cli.core.util;

/**
 * 字符串工具类 - 合并多处重复实现
 */
public final class StrUtils {

    private StrUtils() {}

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
     * 右填充字符串到指定宽度
     */
    public static String padRight(String text, int width) {
        if (text == null) text = "";
        int len = visibleLength(text);
        if (len >= width) return text;
        return text + " ".repeat(width - len);
    }

    /**
     * 去除 ANSI 转义序列
     */
    public static String stripAnsi(String text) {
        if (text == null) return "";
        return text.replaceAll("\033\\[[0-9;]*m", "");
    }
}