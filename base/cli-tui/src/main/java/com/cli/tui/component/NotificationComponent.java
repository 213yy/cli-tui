package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 通知/提示组件
 */
public class NotificationComponent extends BaseComponent {

    public enum Type { SUCCESS, INFO, WARNING, ERROR }

    private Type type = Type.INFO;
    private String message = "";
    private ThemeColors themeColors;

    public NotificationComponent(String message) {
        super("Notification", message.length() + 6, 3);
        this.message = message;
    }

    public NotificationComponent setType(Type type) {
        this.type = type;
                markDirty();
        return this;
    }

    public NotificationComponent setMessage(String message) {
        this.message = message;
                markDirty();
        return this;
    }

    public NotificationComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = getColor();
        String icon = getIcon();
        int innerW = width - 2;
        String content = icon + " " + message;
        int contentW = AnsiUtils.displayWidth(content);
        int pad = Math.max(0, innerW - contentW - 2); // 左右各保留1空格
        int leftPad = pad / 2;
        int rightPad = pad - leftPad;

        output.append(color).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ".repeat(leftPad + 1));
        output.append(AnsiUtils.truncateToWidth(content, innerW - 2));
        output.append(" ".repeat(rightPad + 1));
        output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(color).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    private String getColor() {
        if (themeColors == null) {
            return switch (type) {
                case SUCCESS -> AnsiEscapes.fg256(34, 181, 85);
                case WARNING -> AnsiEscapes.fg256(255, 184, 77);
                case ERROR -> AnsiEscapes.fg256(255, 68, 68);
                default -> AnsiEscapes.fg256(68, 181, 255);
            };
        }
        return switch (type) {
            case SUCCESS -> themeColors.goodFgAnsi();
            case WARNING -> themeColors.warningFgAnsi();
            case ERROR -> themeColors.errorFgAnsi();
            default -> themeColors.infoFgAnsi();
        };
    }

    private String getIcon() {
        return switch (type) {
            case SUCCESS -> "✓";
            case WARNING -> "⚠";
            case ERROR -> "✗";
            default -> "ℹ";
        };
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
