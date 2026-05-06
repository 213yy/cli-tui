package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 临时气泡通知组件 - 2-3秒后自动消失
 * 支持自适应宽度，带边框单行内容展示
 */
public class Toast extends BaseComponent {

    /** 通知类型 */
    public enum Type {
        INFO, SUCCESS, WARNING, ERROR
    }

    /** 最大宽度限制 */
    private static final int MAX_WIDTH = 60;
    /** 最小宽度 */
    private static final int MIN_WIDTH = 10;

    private String message;
    private Type type;
    private final long createTime;
    private final int durationMs;

    /**
     * 构造方法
     *
     * @param message    通知消息
     * @param type       通知类型
     * @param durationMs 显示持续时间（毫秒）
     */
    public Toast(String message, Type type, int durationMs) {
        super("Toast", calculateWidth(message), 3);
        this.message = message != null ? message : "";
        this.type = type != null ? type : Type.INFO;
        this.createTime = System.currentTimeMillis();
        this.durationMs = Math.max(0, durationMs);
    }

    /** 根据消息长度计算组件宽度 */
    private static int calculateWidth(String message) {
        if (message == null) message = "";
        // 图标(1) + 空格(1) + 左右padding各(1) = 4，再加上左右边框(2)
        int totalWidth = AnsiUtils.displayWidth(message) + 6;
        return Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, totalWidth));
    }

    /** 判断是否已过显示时间 */
    public boolean isExpired() {
        return System.currentTimeMillis() - createTime > durationMs;
    }

    /** 设置主题颜色（链式调用） */
    public Toast theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        int innerW = width - 2;
        String color = getColor();
        String icon = getIcon();

        // 消息内容（带图标）
        String content = icon + " " + message;
        int contentDisplayW = AnsiUtils.displayWidth(content);

        // 计算左右填充，使内容居中
        int totalPad = Math.max(0, innerW - contentDisplayW);
        int leftPad = totalPad / 2;

        // 顶部边框
        output.append(color)
            .append(borderChars.topLeft())
            .append(borderChars.hLine(innerW))
            .append(borderChars.topRight())
            .append(AnsiEscapes.RESET)
            .append("\n");

        // 中间内容行
        output.append(color)
            .append(borderChars.vertical())
            .append(AnsiEscapes.RESET);

        output.append(" ".repeat(leftPad));
        output.append(AnsiUtils.truncateToWidth(content, innerW));
        // 补齐剩余宽度
        int visibleContentW = Math.min(contentDisplayW, innerW);
        int remainingPad = Math.max(0, innerW - visibleContentW - leftPad);
        output.append(" ".repeat(remainingPad));

        output.append(color)
            .append(borderChars.vertical())
            .append(AnsiEscapes.RESET)
            .append("\n");

        // 底部边框
        output.append(color)
            .append(borderChars.bottomLeft())
            .append(borderChars.hLine(innerW))
            .append(borderChars.bottomRight())
            .append(AnsiEscapes.RESET);

        return output.toString();
    }

    /** 根据类型和主题获取颜色ANSI序列 */
    private String getColor() {
        if (themeColors == null) {
            return switch (type) {
                case SUCCESS -> AnsiEscapes.fg256(34, 181, 85);
                case WARNING -> AnsiEscapes.fg256(255, 184, 77);
                case ERROR -> AnsiEscapes.fg256(255, 68, 68);
                case INFO -> AnsiEscapes.fg256(68, 181, 255);
            };
        }
        return switch (type) {
            case SUCCESS -> themeColors.goodFgAnsi();
            case WARNING -> themeColors.warningFgAnsi();
            case ERROR -> themeColors.errorFgAnsi();
            case INFO -> themeColors.infoFgAnsi();
        };
    }

    /** 根据类型获取图标 */
    private String getIcon() {
        return switch (type) {
            case SUCCESS -> "✓";
            case WARNING -> "!";
            case ERROR -> "✗";
            case INFO -> "i";
        };
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }

    // ========== Getters ==========

    public String getMessage() {
        return message;
    }

    public Type getType() {
        return type;
    }

    public long getCreateTime() {
        return createTime;
    }

    public int getDurationMs() {
        return durationMs;
    }
}
