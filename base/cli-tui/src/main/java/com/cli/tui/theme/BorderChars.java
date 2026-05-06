package com.cli.tui.theme;

/**
 * 边框字符集 - 根据 BorderStyle 提供对应的边框绘制字符
 * 所有组件应使用此类的字符而非硬编码，以支持边框风格切换
 */
public record BorderChars(
    char horizontal,
    char vertical,
    char topLeft,
    char topRight,
    char bottomLeft,
    char bottomRight,
    char cross,
    char tDown,
    char tUp,
    char tLeft,
    char tRight
) {

    // ========== 各风格预置字符集 ==========

    private static final BorderChars ASCII = new BorderChars(
        '-', '|', '+', '+', '+', '+', '+', '+', '+', '+', '+'
    );

    private static final BorderChars UNICODE_SINGLE = new BorderChars(
        '─', '│', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars UNICODE_DOUBLE = new BorderChars(
        '═', '║', '╔', '╗', '╚', '╝', '╬', '╦', '╩', '╣', '╠'
    );

    private static final BorderChars UNICODE_ROUND = new BorderChars(
        '─', '│', '╭', '╮', '╰', '╯', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars UNICODE_HEAVY = new BorderChars(
        '━', '┃', '┏', '┓', '┗', '┛', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars UNICODE_HEAVY_ROUND = new BorderChars(
        '━', '┃', '╭', '╮', '╰', '╯', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars UNICODE_DASHED = new BorderChars(
        '┄', '┆', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars UNICODE_DASHED_HEAVY = new BorderChars(
        '┅', '┇', '┏', '┓', '┗', '┛', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars DOT = new BorderChars(
        '·', ':', '·', '·', '·', '·', '·', '·', '·', '·', '·'
    );

    private static final BorderChars UNICODE_DOTTED = new BorderChars(
        '┈', '┊', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars UNICODE_DOTTED_HEAVY = new BorderChars(
        '┉', '┋', '┏', '┓', '┗', '┛', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars UNICODE_DOUBLE_DASH = new BorderChars(
        '╌', '╎', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars UNICODE_DOUBLE_DASH_HEAVY = new BorderChars(
        '╍', '╏', '┏', '┓', '┗', '┛', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars MIXED_OUTER_DOUBLE = new BorderChars(
        '═', '│', '╒', '╕', '╘', '╛', '╪', '╤', '╧', '╡', '╞'
    );

    private static final BorderChars MIXED_OUTER_HEAVY = new BorderChars(
        '━', '│', '┍', '┒', '┕', '┙', '┿', '┯', '┷', '┥', '┝'
    );

    private static final BorderChars MIXED_INNER_HEAVY = new BorderChars(
        '─', '┃', '┎', '┑', '┖', '┚', '╂', '┰', '┸', '┨', '┠'
    );

    private static final BorderChars MIXED_OUTER_DOUBLE_V = new BorderChars(
        '─', '║', '╓', '╖', '╙', '╜', '╫', '╥', '╨', '╢', '╟'
    );

    private static final BorderChars MINIMAL = new BorderChars(
        '─', '│', '·', '·', '·', '·', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars BOLD_PLUS = new BorderChars(
        '━', '┃', '+', '+', '+', '+', '+', '+', '+', '+', '+'
    );

    private static final BorderChars CORNER_DOT_LINE = new BorderChars(
        '─', '│', '·', '·', '·', '·', '·', '·', '·', '·', '·'
    );

    private static final BorderChars CORNER_DOT_HEAVY = new BorderChars(
        '━', '┃', '·', '·', '·', '·', '·', '·', '·', '·', '·'
    );

    private static final BorderChars CORNER_DOT_DASH = new BorderChars(
        '┄', '┆', '·', '·', '·', '·', '·', '·', '·', '·', '·'
    );

    private static final BorderChars CORNER_DOT_2DASH = new BorderChars(
        '╌', '╎', '·', '·', '·', '·', '·', '·', '·', '·', '·'
    );

    private static final BorderChars EDGE_DASH_H_DOT_V = new BorderChars(
        '┄', '·', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars EDGE_DOT_H_DASH_V = new BorderChars(
        '·', '┆', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars EDGE_DASH_H_DOT_V_HEAVY = new BorderChars(
        '┄', '·', '┏', '┓', '┗', '┛', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars EDGE_DOT_H_DASH_V_HEAVY = new BorderChars(
        '·', '┆', '┏', '┓', '┗', '┛', '╋', '┳', '┻', '┫', '┣'
    );

    private static final BorderChars EDGE_2DASH_H_DOT_V = new BorderChars(
        '╌', '·', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    private static final BorderChars EDGE_DOT_H_2DASH_V = new BorderChars(
        '·', '╎', '┌', '┐', '└', '┘', '┼', '┬', '┴', '┤', '├'
    );

    // ========== 工厂方法 ==========

    public static BorderChars of(BorderStyle style) {
        return switch (style) {
            case ASCII -> ASCII;
            case UNICODE_SINGLE -> UNICODE_SINGLE;
            case UNICODE_DOUBLE -> UNICODE_DOUBLE;
            case UNICODE_ROUND -> UNICODE_ROUND;
            case UNICODE_HEAVY -> UNICODE_HEAVY;
            case UNICODE_HEAVY_ROUND -> UNICODE_HEAVY_ROUND;
            case UNICODE_DASHED -> UNICODE_DASHED;
            case UNICODE_DASHED_HEAVY -> UNICODE_DASHED_HEAVY;
            case DOT -> DOT;
            case UNICODE_DOTTED -> UNICODE_DOTTED;
            case UNICODE_DOTTED_HEAVY -> UNICODE_DOTTED_HEAVY;
            case UNICODE_DOUBLE_DASH -> UNICODE_DOUBLE_DASH;
            case UNICODE_DOUBLE_DASH_HEAVY -> UNICODE_DOUBLE_DASH_HEAVY;
            case MIXED_OUTER_DOUBLE -> MIXED_OUTER_DOUBLE;
            case MIXED_OUTER_HEAVY -> MIXED_OUTER_HEAVY;
            case MIXED_INNER_HEAVY -> MIXED_INNER_HEAVY;
            case MIXED_OUTER_DOUBLE_V -> MIXED_OUTER_DOUBLE_V;
            case MINIMAL -> MINIMAL;
            case BOLD_PLUS -> BOLD_PLUS;
            case CORNER_DOT_LINE -> CORNER_DOT_LINE;
            case CORNER_DOT_HEAVY -> CORNER_DOT_HEAVY;
            case CORNER_DOT_DASH -> CORNER_DOT_DASH;
            case CORNER_DOT_2DASH -> CORNER_DOT_2DASH;
            case EDGE_DASH_H_DOT_V -> EDGE_DASH_H_DOT_V;
            case EDGE_DOT_H_DASH_V -> EDGE_DOT_H_DASH_V;
            case EDGE_DASH_H_DOT_V_HEAVY -> EDGE_DASH_H_DOT_V_HEAVY;
            case EDGE_DOT_H_DASH_V_HEAVY -> EDGE_DOT_H_DASH_V_HEAVY;
            case EDGE_2DASH_H_DOT_V -> EDGE_2DASH_H_DOT_V;
            case EDGE_DOT_H_2DASH_V -> EDGE_DOT_H_2DASH_V;
        };
    }

    // ========== 便利方法 ==========

    /** 生成水平边框线（重复 n 次） */
    public String hLine(int n) {
        if (n <= 0) return "";
        return String.valueOf(horizontal).repeat(n);
    }

    /** 生成垂直边框线（重复 n 次，每行带换行符，最后一行不带） */
    public String vLine(int n) {
        if (n <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(vertical);
            if (i < n - 1) sb.append('\n');
        }
        return sb.toString();
    }

    /** 绘制完整矩形边框 */
    public String box(int width, int height) {
        if (width < 2 || height < 2) return "";
        StringBuilder sb = new StringBuilder();
        sb.append(topLeft).append(hLine(width - 2)).append(topRight).append('\n');
        for (int i = 0; i < height - 2; i++) {
            sb.append(vertical).append(" ".repeat(width - 2)).append(vertical).append('\n');
        }
        sb.append(bottomLeft).append(hLine(width - 2)).append(bottomRight);
        return sb.toString();
    }

    /** 判断当前是否为 ASCII 风格 */
    public boolean isAscii() {
        return horizontal == '-';
    }
}
