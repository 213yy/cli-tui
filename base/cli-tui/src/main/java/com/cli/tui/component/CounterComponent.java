package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 计数器组件 - 可加减计数的展示
 */
public class CounterComponent extends BaseComponent {

    private int value = 0;
    private int minValue = 0;
    private int maxValue = 100;
    private int step = 1;
    private String label = "Count";
    private ThemeColors themeColors;

    public CounterComponent() {
        super("Counter", 20, 3);
    }

    public CounterComponent setValue(int value) {
        this.value = Math.max(minValue, Math.min(maxValue, value));
                markDirty();
        return this;
    }

    public int getValue() {
        return value;
    }

    public CounterComponent setRange(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
        this.value = Math.max(min, Math.min(max, value));
                markDirty();
        return this;
    }

    public CounterComponent setStep(int step) {
        this.step = step;
                markDirty();
        return this;
    }

    public CounterComponent setLabel(String label) {
        this.label = label;
                markDirty();
        return this;
    }

    public CounterComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public CounterComponent increment() {
        if (value + step <= maxValue) {
            value += step;
        }
        return this;
    }

    public CounterComponent decrement() {
        if (value - step >= minValue) {
            value -= step;
        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String accentColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String fgColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.WHITE;
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int innerW = width - 2;

        // 标签行
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(mutedColor).append(label).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - label.length())));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 数值行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        String valueStr = String.format("  [%04d]  ", value);
        int valueStrW = valueStr.length();
        output.append(fgColor).append(valueStr.substring(0, 3)).append(AnsiEscapes.RESET);
        output.append(accentColor).append(valueStr.substring(3, 7)).append(AnsiEscapes.RESET);
        output.append(fgColor).append(valueStr.substring(7)).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - valueStrW)));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 范围行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        String rangeStr = "(" + minValue + " ~ " + maxValue + ")";
        int rangeStrW = rangeStr.length();
        output.append(mutedColor).append(rangeStr).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - 1 - rangeStrW)));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 底部
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case '+', '=' -> { increment(); yield true; }
            case '-' -> { decrement(); yield true; }
            default -> false;
        };
    }
}