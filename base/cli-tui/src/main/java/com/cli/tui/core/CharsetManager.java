package com.cli.tui.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 字符集管理器 - 支持 Unicode、ASCII、自定义三种边框策略
 * 字符集从配置文件加载，方便后续更改和调整
 */
public class CharsetManager {

    /** 字符集类型 */
    public enum CharsetType {
        UNICODE("unicode"),
        ASCII("ascii"),
        CUSTOM("custom");

        private final String filename;

        CharsetType(String name) {
            this.filename = name + ".properties";
        }

        public String getFilename() {
            return filename;
        }
    }

    private static CharsetManager instance;
    private CharsetType currentType = CharsetType.UNICODE;
    private final Map<String, String> chars = new HashMap<>();

    private CharsetManager() {
        // 在 Windows cmd.exe 上默认使用 ASCII，因为 Unicode 边框字符显示有问题
        // 用户可以按 1/2/3 手动切换字符集
        String forceAscii = System.getProperty("cli.tui.forceAscii", "");
        if ("true".equalsIgnoreCase(forceAscii) ||
            (System.getProperty("os.name", "").toLowerCase().contains("win") &&
             System.getProperty("jline.terminal", "").contains("dumb"))) {
            currentType = CharsetType.ASCII;
        }
        loadCharset(currentType);
    }

    /** 获取单例实例 */
    public static CharsetManager getInstance() {
        if (instance == null) {
            instance = new CharsetManager();
        }
        return instance;
    }

    /** 切换字符集类型 */
    public void setCharsetType(CharsetType type) {
        if (type != currentType) {
            loadCharset(type);
            currentType = type;
        }
    }

    /** 获取当前字符集类型 */
    public CharsetType getCharsetType() {
        return currentType;
    }

    /** 获取字符集名称 */
    public String getCharsetName() {
        return switch (currentType) {
            case UNICODE -> "Unicode";
            case ASCII -> "ASCII";
            case CUSTOM -> "Custom";
        };
    }

    private void loadCharset(CharsetType type) {
        chars.clear();
        String resourcePath = "com/cli/tui/charset/" + type.getFilename();

        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                // 如果配置文件不存在，使用默认字符
                loadDefaultChars(type);
                return;
            }

            Properties props = new Properties();
            props.load(is);

            for (String key : props.stringPropertyNames()) {
                chars.put(key, props.getProperty(key));
            }
        } catch (IOException e) {
            // 加载失败，使用默认字符
            loadDefaultChars(type);
        }

        // 确保所有必需字符都存在
        ensureRequiredChars();
    }

    private void loadDefaultChars(CharsetType type) {
        switch (type) {
            case UNICODE -> loadUnicodeDefaults();
            case ASCII -> loadAsciiDefaults();
            case CUSTOM -> loadCustomDefaults();
        }
    }

    private void loadUnicodeDefaults() {
        chars.put("HL", "─"); chars.put("VL", "│"); chars.put("TL", "┌");
        chars.put("TR", "┐"); chars.put("BL", "└"); chars.put("BR", "┘");
        chars.put("ML", "├"); chars.put("MR", "┤"); chars.put("CR", "┼");
        chars.put("SD", "│"); chars.put("SH", "─");
        chars.put("ARROW_UP", "▲"); chars.put("ARROW_DOWN", "▼");
        chars.put("ARROW_LEFT", "◀"); chars.put("ARROW_RIGHT", "▶");
        chars.put("DOT", "·"); chars.put("ELLIPSIS", "…");
        chars.put("CHECK", "✓"); chars.put("CROSS", "✗");
        chars.put("STAR", "★"); chars.put("BULLET", "•");
        chars.put("COPYRIGHT", "©"); chars.put("REGISTERED", "®"); chars.put("TRADEMARK", "™");
    }

    private void loadAsciiDefaults() {
        chars.put("HL", "-"); chars.put("VL", "|"); chars.put("TL", "+");
        chars.put("TR", "+"); chars.put("BL", "+"); chars.put("BR", "+");
        chars.put("ML", "+"); chars.put("MR", "+"); chars.put("CR", "+");
        chars.put("SD", "|"); chars.put("SH", "-");
        chars.put("ARROW_UP", "^"); chars.put("ARROW_DOWN", "v");
        chars.put("ARROW_LEFT", "<"); chars.put("ARROW_RIGHT", ">");
        chars.put("DOT", "."); chars.put("ELLIPSIS", "...");
        chars.put("CHECK", "+"); chars.put("CROSS", "x");
        chars.put("STAR", "*"); chars.put("BULLET", "*");
        chars.put("COPYRIGHT", "(c)"); chars.put("REGISTERED", "(R)"); chars.put("TRADEMARK", "(TM)");
    }

    private void loadCustomDefaults() {
        chars.put("HL", "="); chars.put("VL", ":"); chars.put("TL", ".");
        chars.put("TR", "."); chars.put("BL", "'"); chars.put("BR", "'");
        chars.put("ML", "+"); chars.put("MR", "+"); chars.put("CR", "+");
        chars.put("SD", ":"); chars.put("SH", "=");
        chars.put("ARROW_UP", "^"); chars.put("ARROW_DOWN", "v");
        chars.put("ARROW_LEFT", "<"); chars.put("ARROW_RIGHT", ">");
        chars.put("DOT", "."); chars.put("ELLIPSIS", "...");
        chars.put("CHECK", "OK"); chars.put("CROSS", "NO");
        chars.put("STAR", "*"); chars.put("BULLET", "*");
        chars.put("COPYRIGHT", "(c)"); chars.put("REGISTERED", "(R)"); chars.put("TRADEMARK", "(TM)");
    }

    private void ensureRequiredChars() {
        // 确保必需字符存在
        String[] required = {"HL", "VL", "TL", "TR", "BL", "BR", "ML", "MR", "CR"};
        for (String key : required) {
            chars.putIfAbsent(key, "+");
        }
    }

    /** 获取字符 */
    public String get(String key) {
        return chars.getOrDefault(key, "?");
    }

    /** 获取字符，带默认值 */
    public String get(String key, String defaultValue) {
        return chars.getOrDefault(key, defaultValue);
    }

    // ========== 边框字符快捷方法 ==========

    /** 水平线 */
    public String hl() { return get("HL"); }

    /** 垂直线 */
    public String vl() { return get("VL"); }

    /** 左上角 */
    public String tl() { return get("TL"); }

    /** 右上角 */
    public String tr() { return get("TR"); }

    /** 左下角 */
    public String bl() { return get("BL"); }

    /** 右下角 */
    public String br() { return get("BR"); }

    /** 左中连接 */
    public String ml() { return get("ML"); }

    /** 右中连接 */
    public String mr() { return get("MR"); }

    /** 十字交叉 */
    public String cr() { return get("CR"); }

    // ========== 特殊字符快捷方法 ==========

    /** 上箭头 */
    public String arrowUp() { return get("ARROW_UP"); }

    /** 下箭头 */
    public String arrowDown() { return get("ARROW_DOWN"); }

    /** 左箭头 */
    public String arrowLeft() { return get("ARROW_LEFT"); }

    /** 右箭头 */
    public String arrowRight() { return get("ARROW_RIGHT"); }

    /** 点 */
    public String dot() { return get("DOT"); }

    /** 省略号 */
    public String ellipsis() { return get("ELLIPSIS"); }

    /** 对勾 */
    public String check() { return get("CHECK"); }

    /** 叉号 */
    public String cross() { return get("CROSS"); }

    /** 星号 */
    public String star() { return get("STAR"); }

    /** 圆点 */
    public String bullet() { return get("BULLET"); }

    // ========== 边框构建快捷方法 ==========

    /** 顶部边框 */
    public String topBorder(int width) {
        int inner = width - 2;
        if (inner < 0) inner = 0;
        return tl() + hl().repeat(inner) + tr();
    }

    /** 底部边框 */
    public String bottomBorder(int width) {
        int inner = width - 2;
        if (inner < 0) inner = 0;
        return bl() + hl().repeat(inner) + br();
    }

    /** 分隔线（垂直左右连接） */
    public String middleBorder(int width) {
        int inner = width - 2;
        if (inner < 0) inner = 0;
        return ml() + hl().repeat(inner) + mr();
    }

    /** 横向分隔线 */
    public String hDivider(int width) {
        int inner = width - 2;
        if (inner < 0) inner = 0;
        return sd() + sh().repeat(inner) + sd();
    }

    /** 单行边框（用于单行组件） */
    public String singleBorder(int width) {
        int inner = width - 2;
        if (inner < 0) inner = 0;
        return tl() + hl().repeat(inner) + tr();
    }

    // 短名称方法
    public String sd() { return get("SD"); }
    public String sh() { return get("SH"); }
}