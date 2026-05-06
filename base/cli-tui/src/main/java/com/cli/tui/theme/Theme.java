package com.cli.tui.theme;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 主题枚举 - 预置多主题
 * RGB 值从 cli-llmfit Theme.java 搬运（已验证与 Rust theme.rs 精确匹配）
 */
public enum Theme {
    DEFAULT("Default"),
    DRACULA("Dracula"),
    SOLARIZED("Solarized"),
    NORD("Nord"),
    MONOKAI("Monokai"),
    GRUVBOX("Gruvbox"),
    CATPPUCCIN_LATTE("Catppuccin Latte"),
    CATPPUCCIN_FRAPPE("Catppuccin Frappé"),
    CATPPUCCIN_MACCHIATO("Catppuccin Macchiato"),
    CATPPUCCIN_MOCHA("Catppuccin Mocha");

    private final String label;

    Theme(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** 获取下一个主题（循环） */
    public Theme next() {
        Theme[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    /** 从标签字符串获取主题 */
    public static Theme fromLabel(String s) {
        if (s == null) return DEFAULT;
        String trimmed = s.trim();
        for (Theme t : values()) {
            if (t.label.equals(trimmed)) {
                return t;
            }
        }
        return DEFAULT;
    }

    /** 获取主题颜色配置 */
    public ThemeColors colors() {
        return switch (this) {
            case DEFAULT -> defaultColors();
            case DRACULA -> draculaColors();
            case SOLARIZED -> solarizedColors();
            case NORD -> nordColors();
            case MONOKAI -> monokaiColors();
            case GRUVBOX -> gruvboxColors();
            case CATPPUCCIN_LATTE -> catppuccinLatteColors();
            case CATPPUCCIN_FRAPPE -> catppuccinFrappeColors();
            case CATPPUCCIN_MACCHIATO -> catppuccinMacchiatoColors();
            case CATPPUCCIN_MOCHA -> catppuccinMochaColors();
        };
    }

    // ========== 颜色配置 - 精确匹配 Rust theme.rs ==========

    /** 默认主题 */
    private static ThemeColors defaultColors() {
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
            new Color(128, 128, 128),       // muted
            new Color(128, 128, 128),       // border
            new Color(0, 204, 0),           // title
            new Color(173, 216, 230),       // highlightBg
            new Color(0, 204, 204),         // accent
            new Color(204, 204, 0),         // accentSecondary
            new Color(0, 204, 0),           // good
            new Color(204, 204, 0),         // warning
            new Color(204, 0, 0),           // error
            new Color(0, 204, 204),         // info
            new Color(0, 204, 0),           // statusBg
            new Color(0, 0, 0),             // statusFg
            Collections.unmodifiableMap(ext)
        );
    }

    /** Dracula 主题 */
    private static ThemeColors draculaColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(80, 250, 123));
        ext.put("scoreMid", new Color(241, 250, 140));
        ext.put("scoreLow", new Color(255, 85, 85));
        ext.put("fitPerfect", new Color(80, 250, 123));
        ext.put("fitGood", new Color(241, 250, 140));
        ext.put("fitMarginal", new Color(189, 147, 249));
        ext.put("fitTight", new Color(255, 85, 85));
        ext.put("modeGpu", new Color(80, 250, 123));
        ext.put("modeMoe", new Color(139, 233, 253));
        ext.put("modeOffload", new Color(241, 250, 140));
        ext.put("modeCpu", new Color(98, 114, 164));
        return new ThemeColors(
            new Color(40, 42, 54),
            new Color(248, 248, 242),
            new Color(98, 114, 164),
            new Color(68, 71, 90),
            new Color(80, 250, 123),
            new Color(68, 71, 90),
            new Color(139, 233, 253),
            new Color(241, 250, 140),
            new Color(80, 250, 123),
            new Color(241, 250, 140),
            new Color(255, 85, 85),
            new Color(139, 233, 253),
            new Color(189, 147, 249),
            new Color(40, 42, 54),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Solarized Dark 主题 */
    private static ThemeColors solarizedColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(133, 153, 0));
        ext.put("scoreMid", new Color(181, 137, 0));
        ext.put("scoreLow", new Color(220, 50, 47));
        ext.put("fitPerfect", new Color(133, 153, 0));
        ext.put("fitGood", new Color(181, 137, 0));
        ext.put("fitMarginal", new Color(211, 54, 130));
        ext.put("fitTight", new Color(220, 50, 47));
        ext.put("modeGpu", new Color(133, 153, 0));
        ext.put("modeMoe", new Color(42, 161, 152));
        ext.put("modeOffload", new Color(181, 137, 0));
        ext.put("modeCpu", new Color(88, 110, 117));
        return new ThemeColors(
            new Color(0, 43, 54),
            new Color(131, 148, 150),
            new Color(88, 110, 117),
            new Color(88, 110, 117),
            new Color(133, 153, 0),
            new Color(7, 54, 66),
            new Color(38, 139, 210),
            new Color(181, 137, 0),
            new Color(133, 153, 0),
            new Color(181, 137, 0),
            new Color(220, 50, 47),
            new Color(38, 139, 210),
            new Color(38, 139, 210),
            new Color(253, 246, 227),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Nord 主题 */
    private static ThemeColors nordColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(163, 190, 140));
        ext.put("scoreMid", new Color(235, 203, 139));
        ext.put("scoreLow", new Color(191, 97, 106));
        ext.put("fitPerfect", new Color(163, 190, 140));
        ext.put("fitGood", new Color(235, 203, 139));
        ext.put("fitMarginal", new Color(180, 142, 173));
        ext.put("fitTight", new Color(191, 97, 106));
        ext.put("modeGpu", new Color(163, 190, 140));
        ext.put("modeMoe", new Color(136, 192, 208));
        ext.put("modeOffload", new Color(235, 203, 139));
        ext.put("modeCpu", new Color(76, 86, 106));
        return new ThemeColors(
            new Color(46, 52, 64),
            new Color(216, 222, 233),
            new Color(76, 86, 106),
            new Color(67, 76, 94),
            new Color(163, 190, 140),
            new Color(59, 66, 82),
            new Color(136, 192, 208),
            new Color(235, 203, 139),
            new Color(163, 190, 140),
            new Color(235, 203, 139),
            new Color(191, 97, 106),
            new Color(136, 192, 208),
            new Color(129, 161, 193),
            new Color(46, 52, 64),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Monokai Pro 主题 */
    private static ThemeColors monokaiColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(166, 226, 46));
        ext.put("scoreMid", new Color(230, 219, 116));
        ext.put("scoreLow", new Color(249, 38, 114));
        ext.put("fitPerfect", new Color(166, 226, 46));
        ext.put("fitGood", new Color(230, 219, 116));
        ext.put("fitMarginal", new Color(174, 129, 255));
        ext.put("fitTight", new Color(249, 38, 114));
        ext.put("modeGpu", new Color(166, 226, 46));
        ext.put("modeMoe", new Color(102, 217, 239));
        ext.put("modeOffload", new Color(230, 219, 116));
        ext.put("modeCpu", new Color(117, 113, 94));
        return new ThemeColors(
            new Color(39, 40, 34),
            new Color(248, 248, 242),
            new Color(117, 113, 94),
            new Color(73, 72, 62),
            new Color(166, 226, 46),
            new Color(73, 72, 62),
            new Color(102, 217, 239),
            new Color(230, 219, 116),
            new Color(166, 226, 46),
            new Color(230, 219, 116),
            new Color(249, 38, 114),
            new Color(102, 217, 239),
            new Color(253, 151, 31),
            new Color(39, 40, 34),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Gruvbox Dark 主题 */
    private static ThemeColors gruvboxColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(184, 187, 38));
        ext.put("scoreMid", new Color(250, 189, 47));
        ext.put("scoreLow", new Color(251, 73, 52));
        ext.put("fitPerfect", new Color(184, 187, 38));
        ext.put("fitGood", new Color(250, 189, 47));
        ext.put("fitMarginal", new Color(211, 134, 155));
        ext.put("fitTight", new Color(251, 73, 52));
        ext.put("modeGpu", new Color(184, 187, 38));
        ext.put("modeMoe", new Color(131, 165, 152));
        ext.put("modeOffload", new Color(250, 189, 47));
        ext.put("modeCpu", new Color(146, 131, 116));
        return new ThemeColors(
            new Color(40, 40, 40),
            new Color(235, 219, 178),
            new Color(146, 131, 116),
            new Color(80, 73, 69),
            new Color(184, 187, 38),
            new Color(60, 56, 54),
            new Color(131, 165, 152),
            new Color(250, 189, 47),
            new Color(184, 187, 38),
            new Color(250, 189, 47),
            new Color(251, 73, 52),
            new Color(131, 165, 152),
            new Color(214, 93, 14),
            new Color(40, 40, 40),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Catppuccin Latte (亮色) */
    private static ThemeColors catppuccinLatteColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(64, 160, 43));
        ext.put("scoreMid", new Color(223, 142, 29));
        ext.put("scoreLow", new Color(210, 15, 57));
        ext.put("fitPerfect", new Color(64, 160, 43));
        ext.put("fitGood", new Color(223, 142, 29));
        ext.put("fitMarginal", new Color(136, 57, 239));
        ext.put("fitTight", new Color(210, 15, 57));
        ext.put("modeGpu", new Color(64, 160, 43));
        ext.put("modeMoe", new Color(4, 165, 229));
        ext.put("modeOffload", new Color(254, 100, 11));
        ext.put("modeCpu", new Color(140, 143, 161));
        return new ThemeColors(
            new Color(239, 241, 245),
            new Color(76, 79, 105),
            new Color(140, 143, 161),
            new Color(172, 176, 190),
            new Color(64, 160, 43),
            new Color(204, 208, 218),
            new Color(30, 102, 245),
            new Color(254, 100, 11),
            new Color(64, 160, 43),
            new Color(223, 142, 29),
            new Color(210, 15, 57),
            new Color(23, 146, 153),
            new Color(136, 57, 239),
            new Color(239, 241, 245),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Catppuccin Frappé */
    private static ThemeColors catppuccinFrappeColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(166, 209, 137));
        ext.put("scoreMid", new Color(229, 200, 144));
        ext.put("scoreLow", new Color(231, 130, 132));
        ext.put("fitPerfect", new Color(166, 209, 137));
        ext.put("fitGood", new Color(229, 200, 144));
        ext.put("fitMarginal", new Color(202, 158, 230));
        ext.put("fitTight", new Color(231, 130, 132));
        ext.put("modeGpu", new Color(166, 209, 137));
        ext.put("modeMoe", new Color(153, 209, 219));
        ext.put("modeOffload", new Color(239, 159, 118));
        ext.put("modeCpu", new Color(131, 139, 167));
        return new ThemeColors(
            new Color(48, 52, 70),
            new Color(198, 208, 245),
            new Color(131, 139, 167),
            new Color(98, 104, 128),
            new Color(166, 209, 137),
            new Color(65, 69, 89),
            new Color(140, 170, 238),
            new Color(239, 159, 118),
            new Color(166, 209, 137),
            new Color(229, 200, 144),
            new Color(231, 130, 132),
            new Color(153, 209, 219),
            new Color(186, 187, 241),
            new Color(35, 38, 52),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Catppuccin Macchiato */
    private static ThemeColors catppuccinMacchiatoColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(166, 218, 149));
        ext.put("scoreMid", new Color(238, 212, 159));
        ext.put("scoreLow", new Color(237, 135, 150));
        ext.put("fitPerfect", new Color(166, 218, 149));
        ext.put("fitGood", new Color(238, 212, 159));
        ext.put("fitMarginal", new Color(198, 160, 246));
        ext.put("fitTight", new Color(237, 135, 150));
        ext.put("modeGpu", new Color(166, 218, 149));
        ext.put("modeMoe", new Color(145, 215, 227));
        ext.put("modeOffload", new Color(245, 169, 127));
        ext.put("modeCpu", new Color(128, 135, 162));
        return new ThemeColors(
            new Color(36, 39, 58),
            new Color(202, 211, 245),
            new Color(128, 135, 162),
            new Color(91, 96, 120),
            new Color(166, 218, 149),
            new Color(54, 58, 79),
            new Color(138, 173, 244),
            new Color(245, 169, 127),
            new Color(166, 218, 149),
            new Color(238, 212, 159),
            new Color(237, 135, 150),
            new Color(145, 215, 227),
            new Color(183, 189, 248),
            new Color(24, 25, 38),
            Collections.unmodifiableMap(ext)
        );
    }

    /** Catppuccin Mocha */
    private static ThemeColors catppuccinMochaColors() {
        Map<String, Color> ext = new LinkedHashMap<>();
        ext.put("scoreHigh", new Color(166, 227, 161));
        ext.put("scoreMid", new Color(249, 226, 175));
        ext.put("scoreLow", new Color(243, 139, 168));
        ext.put("fitPerfect", new Color(166, 227, 161));
        ext.put("fitGood", new Color(249, 226, 175));
        ext.put("fitMarginal", new Color(203, 166, 247));
        ext.put("fitTight", new Color(243, 139, 168));
        ext.put("modeGpu", new Color(166, 227, 161));
        ext.put("modeMoe", new Color(137, 220, 235));
        ext.put("modeOffload", new Color(250, 179, 135));
        ext.put("modeCpu", new Color(127, 132, 156));
        return new ThemeColors(
            new Color(30, 30, 46),
            new Color(205, 214, 244),
            new Color(127, 132, 156),
            new Color(88, 91, 112),
            new Color(166, 227, 161),
            new Color(49, 50, 68),
            new Color(137, 180, 250),
            new Color(250, 179, 135),
            new Color(166, 227, 161),
            new Color(249, 226, 175),
            new Color(243, 139, 168),
            new Color(137, 220, 235),
            new Color(180, 190, 254),
            new Color(17, 17, 27),
            Collections.unmodifiableMap(ext)
        );
    }
}
