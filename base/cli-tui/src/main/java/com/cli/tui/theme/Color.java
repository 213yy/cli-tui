package com.cli.tui.theme;

/**
 * 类型安全的 RGB 颜色记录
 * 替代 int[] 数组，提供 ANSI 转换、颜色操作、亮度计算
 */
public record Color(int r, int g, int b) {

    public Color {
        if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
            throw new IllegalArgumentException("RGB values must be 0-255, got: " + r + "," + g + "," + b);
        }
    }

    // ========== ANSI 转换 ==========

    /** 前景色 ANSI 转义序列 */
    public String toFgAnsi() {
        return "\033[38;2;" + r + ";" + g + ";" + b + "m";
    }

    /** 背景色 ANSI 转义序列 */
    public String toBgAnsi() {
        return "\033[48;2;" + r + ";" + g + ";" + b + "m";
    }

    /** 前景色 ANSI + BOLD */
    public String toFgBoldAnsi() {
        return "\033[1;38;2;" + r + ";" + g + ";" + b + "m";
    }

    // ========== 颜色操作 ==========

    /** 提亮 */
    public Color lighten(int amount) {
        return new Color(
            Math.min(255, r + amount),
            Math.min(255, g + amount),
            Math.min(255, b + amount)
        );
    }

    /** 加深 */
    public Color darken(int amount) {
        return new Color(
            Math.max(0, r - amount),
            Math.max(0, g - amount),
            Math.max(0, b - amount)
        );
    }

    /** 亮度（0.0 ~ 1.0） */
    public double luminance() {
        return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
    }

    /** 基于亮度自动计算对比前景色 */
    public Color contrastFg() {
        return luminance() > 0.5 ? darken(80) : lighten(80);
    }

    /** 混合颜色（ratio=0 返回 this，ratio=1 返回 other） */
    public Color mix(Color other, double ratio) {
        double a = 1.0 - ratio;
        return new Color(
            (int) (r * a + other.r * ratio),
            (int) (g * a + other.g * ratio),
            (int) (b * a + other.b * ratio)
        );
    }

    // ========== 兼容桥接 ==========

    /** 从 int[] 转换（null 安全） */
    public static Color of(int[] rgb) {
        return rgb == null ? null : new Color(rgb[0], rgb[1], rgb[2]);
    }

    /** 转回 int[] */
    public int[] toRgb() {
        return new int[]{r, g, b};
    }

    // ========== null 安全的静态工具 ==========

    /** null 安全的前景色 ANSI（null 返回空字符串） */
    public static String fgAnsi(Color c) {
        return c == null ? "" : c.toFgAnsi();
    }

    /** null 安全的背景色 ANSI（null 返回空字符串） */
    public static String bgAnsi(Color c) {
        return c == null ? "" : c.toBgAnsi();
    }

    /** null 安全的前景色 ANSI + BOLD */
    public static String fgBoldAnsi(Color c) {
        return c == null ? "" : c.toFgBoldAnsi();
    }

    @Override
    public String toString() {
        return "rgb(" + r + "," + g + "," + b + ")";
    }
}
