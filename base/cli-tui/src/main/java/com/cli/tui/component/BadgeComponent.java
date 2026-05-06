package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 徽章组件 - 状态标签展示
 */
public class BadgeComponent extends BaseComponent {

    public enum Style {
        SUCCESS, WARNING, ERROR, INFO, ACCENT
    }

    private String text = "";
    private Style style = Style.INFO;
    private ThemeColors themeColors;

    public BadgeComponent() {
        super("Badge", 10, 1);
    }

    public BadgeComponent setText(String text) {
        this.text = text;
                markDirty();
        return this;
    }

    public BadgeComponent setStyle(Style style) {
        this.style = style;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public BadgeComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String color = getColor();
        output.append(color).append("[").append(text).append("]").append(RESET);

        return output.toString();
    }

    private String getColor() {
        if (themeColors == null) {
            return switch (style) {
                case SUCCESS -> AnsiEscapes.fg256(34, 181, 85);
                case WARNING -> AnsiEscapes.fg256(255, 184, 77);
                case ERROR -> AnsiEscapes.fg256(255, 68, 68);
                case INFO -> AnsiEscapes.fg256(68, 181, 255);
                case ACCENT -> AnsiEscapes.fg256(255, 140, 66);
            };
        }
        return switch (style) {
            case SUCCESS -> themeColors.goodFgAnsi();
            case WARNING -> themeColors.warningFgAnsi();
            case ERROR -> themeColors.errorFgAnsi();
            case INFO -> themeColors.infoFgAnsi();
            case ACCENT -> themeColors.accentFgAnsi();
        };
    }

    @Override
    public boolean handleKey(int key) {
        // 徽章本身无交互
        return false;
    }
}
