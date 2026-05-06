package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 环形进度组件
 */
public class ProgressRingComponent extends BaseComponent {

    private int value = 0;
    private ThemeColors themeColors;

    public ProgressRingComponent() {
        super("ProgressRing", 16, 1);
    }

    public ProgressRingComponent setValue(int value) {
        this.value = Math.max(0, Math.min(100, value));
                markDirty();
        return this;
    }

    public int getValue() {
        return value;
    }

    public ProgressRingComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String bgColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(85, 85, 85);

        int filled = (value * 10) / 100;
        output.append("[");
        for (int i = 0; i < 10; i++) {
            if (i < filled) {
                output.append(color).append("●").append(AnsiEscapes.RESET);
            } else {
                output.append(bgColor).append("○").append(AnsiEscapes.RESET);
            }
        }
        output.append("] ").append(value).append("%");
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                value = Math.max(0, value - 5);
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                value = Math.min(100, value + 5);
                yield true;
            }
            default -> false;
        };
    }
}
