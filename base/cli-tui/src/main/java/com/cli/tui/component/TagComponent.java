package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 标签组件
 */
@Deprecated
public class TagComponent extends BaseComponent {

    public enum Style { DEFAULT, SUCCESS, WARNING, ERROR, INFO }

    private String text = "";
    private Style style = Style.DEFAULT;
    private ThemeColors themeColors;

    public TagComponent(String text) {
        super("Tag", text.length() + 4, 1);
        this.text = text;
    }

    public TagComponent setText(String text) {
        this.text = text;
                markDirty();
        return this;
    }

    public TagComponent setStyle(Style style) {
        this.style = style;
                markDirty();
        return this;
    }

    public TagComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = getColor();
        output.append(color).append("[").append(text).append("]").append(AnsiEscapes.RESET);
        return output.toString();
    }

    private String getColor() {
        if (themeColors == null) {
            return switch (style) {
                case SUCCESS -> AnsiEscapes.fg256(34, 181, 85);
                case WARNING -> AnsiEscapes.fg256(255, 184, 77);
                case ERROR -> AnsiEscapes.fg256(255, 68, 68);
                case INFO -> AnsiEscapes.fg256(68, 181, 255);
                default -> AnsiEscapes.fg256(128, 128, 128);
            };
        }
        return switch (style) {
            case SUCCESS -> themeColors.goodFgAnsi();
            case WARNING -> themeColors.warningFgAnsi();
            case ERROR -> themeColors.errorFgAnsi();
            case INFO -> themeColors.infoFgAnsi();
            default -> themeColors.mutedFgAnsi();
        };
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
