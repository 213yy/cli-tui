package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 警告提示组件 - 消息警示
 */
public class AlertComponent extends BaseComponent {

    public enum Type {
        SUCCESS, WARNING, ERROR, INFO
    }

    private Type type = Type.INFO;
    private String message = "";
    private String title = "";
    private ThemeColors themeColors;

    public AlertComponent(int width) {
        super("Alert", width, 3);
    }

    public AlertComponent setType(Type type) {
        this.type = type;
                markDirty();
        return this;
    }

    public AlertComponent setMessage(String message) {
        this.message = message;
                markDirty();
        return this;
    }

    public AlertComponent setTitle(String title) {
        this.title = title;
                markDirty();
        return this;
    }

    public String getTitle() {
        return title;
    }

    public Type getType() {
        return type;
    }

    /** 设置主题颜色 */
    public AlertComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        int innerW = width - 2;
        String color = getColor();
        String prefix = getPrefix();

        // 顶部边框
        output.append(color).append("+").append("-".repeat(innerW)).append("+").append(RESET).append("\n");

        // 标题行（如果有）
        if (!title.isEmpty()) {
            output.append(color).append("|").append(RESET).append(" ");
            output.append(AnsiEscapes.BOLD).append(color);
            output.append(AnsiUtils.centerText(prefix + " " + title, innerW - 2));
            output.append(RESET).append(" ");
            output.append(color).append("|").append(RESET).append("\n");
        }

        // 消息行
        output.append(color).append("|").append(RESET).append(" ");
        output.append(AnsiUtils.centerText(message, innerW - 2));
        output.append(" ");
        output.append(color).append("|").append(RESET).append("\n");

        // 底部边框
        output.append(color).append("+").append("-".repeat(innerW)).append("+").append(RESET);

        return output.toString();
    }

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

    private String getPrefix() {
        return switch (type) {
            case SUCCESS -> "✓";
            case WARNING -> "⚠";
            case ERROR -> "✗";
            case INFO -> "ℹ";
        };
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
