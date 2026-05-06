package com.cli.tui.core;

/**
 * ANSI 转义序列工具类
 */
public final class AnsiEscapes {

    public static final String RESET = "\033[0m";
    public static final String BOLD = "\033[1m";
    public static final String DIM = "\033[2m";
    public static final String ITALIC = "\033[3m";
    public static final String UNDERLINE = "\033[4m";
    public static final String REVERSE = "\033[7m";

    // 前景色
    public static final String BLACK = "\033[30m";
    public static final String RED = "\033[31m";
    public static final String GREEN = "\033[32m";
    public static final String YELLOW = "\033[33m";
    public static final String BLUE = "\033[34m";
    public static final String MAGENTA = "\033[35m";
    public static final String CYAN = "\033[36m";
    public static final String WHITE = "\033[37m";

    // 背景色
    public static final String BG_BLACK = "\033[40m";
    public static final String BG_RED = "\033[41m";
    public static final String BG_GREEN = "\033[42m";
    public static final String BG_YELLOW = "\033[43m";
    public static final String BG_BLUE = "\033[44m";
    public static final String BG_MAGENTA = "\033[45m";
    public static final String BG_CYAN = "\033[46m";
    public static final String BG_WHITE = "\033[47m";

    // 256 色前景
    public static String fg256(int r, int g, int b) {
        return "\033[38;2;" + r + ";" + g + ";" + b + "m";
    }

    // 256 色背景
    public static String bg256(int r, int g, int b) {
        return "\033[48;2;" + r + ";" + g + ";" + b + "m";
    }

    // 清除屏幕
    public static final String CLEAR_SCREEN = "\033[2J";
    public static final String CLEAR_LINE = "\033[2K";
    public static final String ERASE_TO_END_OF_SCREEN = "\033[J";

    // 光标移动
    public static String moveTo(int col, int row) {
        return "\033[" + row + ";" + col + "H";
    }

    // 光标上移
    public static String cursorUp(int n) {
        return "\033[" + n + "A";
    }

    // 光标下移
    public static String cursorDown(int n) {
        return "\033[" + n + "B";
    }

    // 光标右移
    public static String cursorRight(int n) {
        return "\033[" + n + "C";
    }

    // 光标左移
    public static String cursorLeft(int n) {
        return "\033[" + n + "D";
    }

    // 隐藏光标
    public static final String HIDE_CURSOR = "\033[?25l";
    // 显示光标
    public static final String SHOW_CURSOR = "\033[?25h";

    private AnsiEscapes() {}

    /**
     * 加粗文本
     */
    public static String bold(String text) {
        return BOLD + text + RESET;
    }

    /**
     * 构建带样式的文本
     */
    public static String styled(String text, String... codes) {
        StringBuilder sb = new StringBuilder();
        for (String code : codes) {
            sb.append(code);
        }
        sb.append(text);
        sb.append(RESET);
        return sb.toString();
    }

    /**
     * 去除 ANSI 样式后的字符串长度
     * @deprecated 使用 {@link AnsiUtils#visibleLength(String)}
     */
    @Deprecated
    public static int stripAnsiLen(String text) {
        return AnsiUtils.visibleLength(text);
    }
}
