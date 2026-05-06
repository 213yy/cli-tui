package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 分隔线组件
 */
public class Divider extends BaseComponent {

    private String style = "-";
    private ThemeColors themeColors;

    public Divider() {
        super("Divider", 0, 1);
    }

    public Divider(String style) {
        super("Divider", 0, 1);
        this.style = style;
    }

    public Divider theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        output.append(color).append(style.repeat(width > 0 ? width : 40)).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
