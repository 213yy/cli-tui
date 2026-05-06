package com.cli.tui.core;

/**
 * Unicode 字符宽度计算工具
 * 参考 Unicode 标准 East Asian Width 属性
 *
 * 字符分为：
 * - Narrow (Na): 宽度为 1，如 ASCII 字符
 * - Wide (W): 宽度为 2，如 CJK 汉字
 * - Ambiguous (A): 宽度取决于上下文，终端通常处理为 1
 * - Halfwidth (H): 宽度为 1
 * - Fullwidth (F): 宽度为 2
 * - Not Atomic (N): 宽度为 0，如控制字符
 */
public final class UnicodeWidth {

    private UnicodeWidth() {}

    /**
     * 计算单个字符的显示宽度
     * @param ch 字符
     * @return 宽度 (0, 1, 或 2)
     */
    public static int charWidth(int ch) {
        // 控制字符返回 0
        if (ch < 0x20 || (ch >= 0x7F && ch < 0xA0)) return 0;

        // ASCII 范围 (0x0020 - 0x007E) - 宽度为 1
        if (ch >= 0x20 && ch <= 0x7E) return 1;

        // CJK 统一汉字 (4E00-9FFF) - 宽度为 2
        if (ch >= 0x4E00 && ch <= 0x9FFF) return 2;

        // CJK 扩展A (3400-4DBF) - 宽度为 2
        if (ch >= 0x3400 && ch <= 0x4DBF) return 2;

        // CJK 扩展B (代理对，需特殊处理，这里粗略估计)
        if (ch >= 0x20000 && ch <= 0x2FA1F) return 2;

        // 日文平假名 (3040-309F) - 宽度为 2
        if (ch >= 0x3040 && ch <= 0x309F) return 2;

        // 日文片假名 (30A0-30FF) - 宽度为 2
        if (ch >= 0x30A0 && ch <= 0x30FF) return 2;

        // 韩文拼音 (AC00-D7AF) - 宽度为 2
        if (ch >= 0xAC00 && ch <= 0xD7AF) return 2;

        // 全角ASCII (FF01-FF5E) - 宽度为 2
        if (ch >= 0xFF01 && ch <= 0xFF5E) return 2;

        // 中文标点 (3000-303F) - 宽度为 2
        if (ch >= 0x3000 && ch <= 0x303F) return 2;

        // 特殊全角 (FF60-FF9F) - 宽度为 1
        if (ch >= 0xFF60 && ch <= 0xFF9F) return 1;

        // =====================
        // Unicode 边框字符 - 这些在大多数终端占 1 列
        // =====================

        // Box Drawing (2500-257F) - 通常占 1 列
        if (ch >= 0x2500 && ch <= 0x257F) return 1;

        // Block Elements (2580-259F) - 通常占 1 列
        if (ch >= 0x2580 && ch <= 0x259F) return 1;

        // Geometric Shapes (25A0-25FF) - 通常占 1 列
        if (ch >= 0x25A0 && ch <= 0x25FF) return 1;

        // Miscellaneous Symbols (2600-26FF) - 通常占 1 列
        if (ch >= 0x2600 && ch <= 0x26FF) return 1;

        // Dingbats (2700-27BF) - 通常占 1 列
        if (ch >= 0x2700 && ch <= 0x27BF) return 1;

        // 希腊字母 (0370-03FF) - 宽度为 1
        if (ch >= 0x0370 && ch <= 0x03FF) return 1;

        // 西里尔字母 (0400-04FF) - 宽度为 1
        if (ch >= 0x0400 && ch <= 0x04FF) return 1;

        // 箭头 (2190-21FF) - 通常占 1 列
        if (ch >= 0x2190 && ch <= 0x21FF) return 1;

        // 数学运算符 (2200-22FF) - 通常占 1 列
        if (ch >= 0x2200 && ch <= 0x22FF) return 1;

        // 私有使用区 (E000-F8FF) - 通常占 1 列
        if (ch >= 0xE000 && ch <= 0xF8FF) return 1;

        // 兼容修饰符字母 (0900-097F) - 宽度为 1
        if (ch >= 0x0900 && ch <= 0x097F) return 1;

        // 阿拉伯文 (0600-06FF) - 宽度为 1
        if (ch >= 0x0600 && ch <= 0x06FF) return 1;

        // 希伯来文 (0590-05FF) - 宽度为 1
        if (ch >= 0x0590 && ch <= 0x05FF) return 1;

        // 泰文 (0E00-0E7F) - 宽度为 1
        if (ch >= 0x0E00 && ch <= 0x0E7F) return 1;

        // 泰米尔文 (0B80-0BFF) - 宽度为 1
        if (ch >= 0x0B80 && ch <= 0x0BFF) return 1;

        // 其他东南亚文字 - 宽度为 2
        if (ch >= 0x1000 && ch <= 0x109F) return 2; // 缅甸文
        if (ch >= 0x1780 && ch <= 0x17FF) return 2; // 高棉文
        if (ch >= 0x1980 && ch <= 0x19DF) return 2; // 老挝文

        // 蒙古文 (1800-18AF) - 宽度为 1
        if (ch >= 0x1800 && ch <= 0x18AF) return 1;

        // 越南文 (20A0-20CF) - 特殊处理
        if (ch >= 0x20A0 && ch <= 0x20CF) return 1;

        // Emoji / Symbols and Pictographs (1F300-1F5FF, 1F600-1F64F, 1F680-1F6FF, 1F900-1F9FF, 1FA00-1FAFF)
        if (ch >= 0x1F300 && ch <= 0x1F5FF) return 2;
        if (ch >= 0x1F600 && ch <= 0x1F64F) return 2;
        if (ch >= 0x1F680 && ch <= 0x1F6FF) return 2;
        if (ch >= 0x1F900 && ch <= 0x1F9FF) return 2;
        if (ch >= 0x1FA00 && ch <= 0x1FAFF) return 2;

        // 默认：尝试使用 Java 的字符宽度属性
        // Character.getType() 返回 SPACE_SEPARATOR 等类型时为 1
        // 返回 LINE_SEPARATOR, PARAGRAPH_SEPARATOR 等为 0
        int type = Character.getType(ch);
        if (type == Character.CONTROL ||
            type == Character.FORMAT ||
            type == Character.NON_SPACING_MARK ||
            type == Character.ENCLOSING_MARK ||
            type == Character.LETTER_NUMBER) {
            return 0;
        }

        // 大部分其他字符默认宽度为 1
        return 1;
    }

    /**
     * 计算字符串的显示宽度
     * @param s 字符串（可包含 ANSI 转义序列）
     * @return 显示宽度
     */
    public static int width(String s) {
        if (s == null || s.isEmpty()) return 0;

        int width = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);

            // 检测 ANSI 转义序列并跳过
            if (ch == '\033' && i + 1 < s.length() && s.charAt(i + 1) == '[') {
                // 跳过 ANSI 序列直到 'm'
                int j = s.indexOf('m', i);
                if (j > i) {
                    i = j;
                    continue;
                }
            }

            // 处理代理对（Unicode 超过 BMP）
            if (Character.isHighSurrogate(ch)) {
                if (i + 1 < s.length() && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int codePoint = s.codePointAt(i);
                    width += charWidth(codePoint);
                    i++; // 跳过低代理
                    continue;
                }
            }

            width += charWidth(ch);
        }
        return width;
    }

    /**
     * 快速检测字符是否为宽字符（CJK 等占2列的字符）
     */
    public static boolean isWideChar(int ch) {
        return charWidth(ch) == 2;
    }
}