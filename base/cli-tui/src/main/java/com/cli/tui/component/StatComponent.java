package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 统计卡片组件
 */
public class StatComponent extends BaseComponent {

    private String label = "";
    private String value = "";
    private String trend = "";
    private ThemeColors themeColors;

    public StatComponent(String label, String value) {
        super("Stat", 15, 4);
        this.label = label;
        this.value = value;
    }

    public StatComponent setTrend(String trend) {
        this.trend = trend;
                markDirty();
        return this;
    }

    public StatComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String labelColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String valueColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String trendColor = trend.startsWith("+") ?
            (themeColors != null ? themeColors.goodFgAnsi() : AnsiEscapes.fg256(34, 181, 85)) :
            (themeColors != null ? themeColors.errorFgAnsi() : AnsiEscapes.fg256(255, 68, 68));

        int innerW = width - 2;
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(labelColor).append(label).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - label.length())));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(valueColor).append(value).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - value.length())));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(trendColor).append(trend).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - trend.length())));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
