package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 进度滑块组件 - 带滑块的进度显示
 */
public class ProgressSliderComponent extends BaseComponent {

    private int value = 50;      // 0-100
    private int minValue = 0;
    private int maxValue = 100;
    private String label = "";
    private ThemeColors themeColors;

    public ProgressSliderComponent() {
        super("ProgressSlider", 40, 3);
    }

    public ProgressSliderComponent setValue(int value) {
        this.value = Math.max(minValue, Math.min(maxValue, value));
                markDirty();
        return this;
    }

    public int getValue() {
        return value;
    }

    public ProgressSliderComponent setRange(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
                markDirty();
        return this;
    }

    public ProgressSliderComponent setLabel(String label) {
        this.label = label;
                markDirty();
        return this;
    }

    public ProgressSliderComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String fgColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.WHITE;
        String accentColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String goodColor = themeColors != null ? themeColors.goodFgAnsi() : AnsiEscapes.fg256(0, 200, 100);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int sliderWidth = width - 6; // 为 " [" 和 "] " 各3列预留
        int pos = (value * Math.max(1, sliderWidth)) / 100;

        // 标签行
        int innerW = width - 2;
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        if (!label.isEmpty()) {
            output.append(fgColor).append(label).append(AnsiEscapes.RESET);
        }
        output.append(" ".repeat(Math.max(0, innerW - 1 - label.length())));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 滑块行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append("[");
        for (int i = 0; i < sliderWidth; i++) {
            if (i < pos) {
                output.append(goodColor).append("█").append(AnsiEscapes.RESET);
            } else if (i == pos) {
                output.append(accentColor).append("▶").append(AnsiEscapes.RESET);
            } else {
                output.append(mutedColor).append(borderChars.horizontal()).append(AnsiEscapes.RESET);
            }
        }
        output.append("]");
        output.append(" ").append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 数值行
        String valStr = String.format("%d%%", value);
        int valStrW = valStr.length();
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(fgColor).append(valStr).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - valStrW)));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 底部
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(width - 2)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                if (value > minValue) value--;
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                if (value < maxValue) value++;
                yield true;
            }
            default -> false;
        };
    }
}