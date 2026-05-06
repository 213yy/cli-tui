package com.cli.tui.theme;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一主题颜色 - Color 类型
 * 14个基础字段 + Map&lt;String, Color&gt; extended（域特有色）
 * bg/fg 为 null 表示使用终端默认（Reset）
 */
public record ThemeColors(
    Color bg,
    Color fg,
    Color muted,
    Color border,
    Color title,
    Color highlightBg,
    Color accent,
    Color accentSecondary,
    Color good,
    Color warning,
    Color error,
    Color info,
    Color statusBg,
    Color statusFg,
    Map<String, Color> extended
) {

    // ========== 构造器便利方法 ==========

    /** 无扩展色的构造器 */
    public ThemeColors(Color bg, Color fg, Color muted, Color border, Color title,
                       Color highlightBg, Color accent, Color accentSecondary,
                       Color good, Color warning, Color error, Color info,
                       Color statusBg, Color statusFg) {
        this(bg, fg, muted, border, title, highlightBg, accent, accentSecondary,
             good, warning, error, info, statusBg, statusFg, Map.of());
    }

    // ========== ANSI 便利方法 ==========

    /** 前景色 ANSI */
    public String fgAnsi() { return Color.fgAnsi(fg); }

    /** 背景色 ANSI */
    public String bgAnsi() { return Color.bgAnsi(bg); }

    /** 边框前景色 ANSI */
    public String borderFgAnsi() { return Color.fgAnsi(border); }

    /** 标题前景色 ANSI */
    public String titleFgAnsi() { return Color.fgAnsi(title); }

    /** 标题背景色 ANSI */
    public String titleBgAnsi() { return Color.bgAnsi(title); }

    /** 高亮背景色 ANSI */
    public String highlightBgAnsi() { return Color.bgAnsi(highlightBg); }

    /** 高亮前景色 ANSI（亮度对比自动计算） */
    public String highlightFgAnsi() {
        if (highlightBg == null) return "";
        return highlightBg.contrastFg().toFgAnsi();
    }

    /** 高亮前景色 ANSI + BOLD */
    public String highlightFgBoldAnsi() {
        if (highlightBg == null) return "";
        return highlightBg.contrastFg().toFgBoldAnsi();
    }

    /** 柔和色前景 ANSI */
    public String mutedFgAnsi() { return Color.fgAnsi(muted); }

    /** 强调色前景 ANSI */
    public String accentFgAnsi() { return Color.fgAnsi(accent); }

    /** 次强调色前景 ANSI */
    public String accentSecondaryFgAnsi() { return Color.fgAnsi(accentSecondary); }

    /** 良好前景 ANSI */
    public String goodFgAnsi() { return Color.fgAnsi(good); }

    /** 警告前景 ANSI */
    public String warningFgAnsi() { return Color.fgAnsi(warning); }

    /** 错误前景 ANSI */
    public String errorFgAnsi() { return Color.fgAnsi(error); }

    /** 信息前景 ANSI */
    public String infoFgAnsi() { return Color.fgAnsi(info); }

    /** 状态栏背景色 ANSI */
    public String statusBgAnsi() { return Color.bgAnsi(statusBg); }

    /** 状态栏前景色 ANSI */
    public String statusFgAnsi() { return Color.fgAnsi(statusFg); }

    // ========== 向后兼容别名 ==========

    /** @deprecated 使用 highlightBgAnsi() */
    public String selectedBg() { return highlightBgAnsi(); }

    /** @deprecated 使用 mutedFgAnsi() */
    public String dimFg() { return mutedFgAnsi(); }

    /** @deprecated 使用 borderFgAnsi() */
    public String borderFg() { return borderFgAnsi(); }

    /** @deprecated 使用 titleFgAnsi() */
    public String titleFg() { return titleFgAnsi(); }

    /** @deprecated 使用 titleBgAnsi() */
    public String titleBg() { return titleBgAnsi(); }

    /** @deprecated 使用 goodFgAnsi() */
    public String successFg() { return goodFgAnsi(); }

    /** @deprecated 使用 errorFgAnsi() */
    public String errorFg() { return errorFgAnsi(); }

    /** @deprecated 使用 warningFgAnsi() */
    public String warningFg() { return warningFgAnsi(); }

    /** @deprecated 使用 accentFgAnsi() */
    public String cursorFg() { return accentFgAnsi(); }

    /** @deprecated 使用 highlightBgAnsi() */
    public String cursorBg() { return highlightBgAnsi(); }

    /** @deprecated 使用 highlightFgAnsi() */
    public String selectedFg() { return highlightFgAnsi(); }

    /** @deprecated 使用 accentFgAnsi() */
    public String headerFg() { return accentFgAnsi(); }

    // ========== 扩展色访问 ==========

    /** 获取扩展色前景 ANSI */
    public String extendedFgAnsi(String key) {
        Color color = extended != null ? extended.get(key) : null;
        return Color.fgAnsi(color);
    }

    /** 获取扩展色背景 ANSI */
    public String extendedBgAnsi(String key) {
        Color color = extended != null ? extended.get(key) : null;
        return Color.bgAnsi(color);
    }

    /** 获取扩展色 Color */
    public Color extendedColor(String key) {
        return extended != null ? extended.get(key) : null;
    }

    /** 创建带扩展色的副本 */
    public ThemeColors withExtended(String key, Color color) {
        Map<String, Color> newExtended = extended != null
            ? new LinkedHashMap<>(extended)
            : new LinkedHashMap<>();
        newExtended.put(key, color);
        return new ThemeColors(bg, fg, muted, border, title, highlightBg,
            accent, accentSecondary, good, warning, error, info,
            statusBg, statusFg, Collections.unmodifiableMap(newExtended));
    }

    // ========== 向后兼容静态工具 ==========

    /** int[] 转前景色 ANSI，null 返回空字符串 */
    public static String toFgAnsi(int[] color) {
        return Color.fgAnsi(Color.of(color));
    }

    /** int[] 转背景色 ANSI，null 返回空字符串 */
    public static String toBgAnsi(int[] color) {
        return Color.bgAnsi(Color.of(color));
    }

    /** int[] 转前景色 ANSI + BOLD */
    public static String toFgBoldAnsi(int[] color) {
        return Color.fgBoldAnsi(Color.of(color));
    }

    // ========== 预置主题工厂 ==========

    /** 默认主题 */
    public static ThemeColors defaultColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(0, 204, 0));
        ext.put("scoreMid", new Color(204, 204, 0));
        ext.put("scoreLow", new Color(204, 0, 0));
        ext.put("fitPerfect", new Color(0, 204, 0));
        ext.put("fitGood", new Color(204, 204, 0));
        ext.put("fitMarginal", new Color(204, 0, 204));
        ext.put("fitTight", new Color(204, 0, 0));
        ext.put("modeGpu", new Color(0, 204, 0));
        ext.put("modeMoe", new Color(0, 204, 204));
        ext.put("modeOffload", new Color(204, 204, 0));
        ext.put("modeCpu", new Color(128, 128, 128));
        return new ThemeColors(
            null,                           // bg: 终端默认
            null,                           // fg: 终端默认
            new Color(128, 128, 128),       // muted: DarkGray
            new Color(128, 128, 128),       // border: DarkGray
            new Color(0, 204, 0),           // title: Green
            new Color(173, 216, 230),       // highlightBg: LightBlue
            new Color(0, 204, 204),         // accent: Cyan
            new Color(204, 204, 0),         // accentSecondary: Yellow
            new Color(0, 204, 0),           // good: Green
            new Color(204, 204, 0),         // warning: Yellow
            new Color(204, 0, 0),           // error: Red
            new Color(0, 204, 204),         // info: Cyan
            new Color(0, 204, 0),           // statusBg: Green
            new Color(0, 0, 0),             // statusFg: Black
            Collections.unmodifiableMap(ext)
        );
    }

    /** 深色主题 */
    public static ThemeColors darkColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(80, 250, 123));
        ext.put("scoreMid", new Color(241, 250, 140));
        ext.put("scoreLow", new Color(255, 85, 85));
        return new ThemeColors(
            new Color(30, 30, 40),          // bg
            new Color(248, 248, 248),        // fg
            new Color(85, 85, 85),           // muted
            new Color(91, 158, 245),         // border
            new Color(91, 158, 245),         // title
            new Color(0, 120, 180),          // highlightBg
            new Color(91, 158, 245),         // accent
            new Color(241, 250, 140),        // accentSecondary
            new Color(80, 250, 123),         // good
            new Color(241, 250, 140),        // warning
            new Color(255, 85, 85),          // error
            new Color(139, 233, 253),        // info
            new Color(91, 158, 245),         // statusBg
            new Color(248, 248, 248),        // statusFg
            Collections.unmodifiableMap(ext)
        );
    }
}
