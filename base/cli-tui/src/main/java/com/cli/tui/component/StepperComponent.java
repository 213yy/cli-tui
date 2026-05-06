package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 步进器组件
 */
public class StepperComponent extends BaseComponent {

    private int value = 0;
    private int minValue = 0;
    private int maxValue = 100;
    private int step = 1;
    private String label = "";
    private ThemeColors themeColors;

    public StepperComponent(String label) {
        super("Stepper", 20, 1);
        this.label = label;
    }

    public StepperComponent setRange(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
                markDirty();
        return this;
    }

    public StepperComponent setValue(int value) {
        this.value = Math.max(minValue, Math.min(maxValue, value));
                markDirty();
        return this;
    }

    public int getValue() {
        return value;
    }

    public StepperComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String labelColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String btnColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String valueColor = themeColors != null ? themeColors.goodFgAnsi() : AnsiEscapes.fg256(34, 181, 85);

        output.append(labelColor).append(label).append(": ").append(AnsiEscapes.RESET);
        output.append(btnColor).append("[-]").append(AnsiEscapes.RESET).append(" ");
        output.append(valueColor).append(String.format("%3d", value)).append(AnsiEscapes.RESET).append(" ");
        output.append(btnColor).append("[+]").append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h', '-' -> {
                value = Math.max(minValue, value - step);
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l', '+' -> {
                value = Math.min(maxValue, value + step);
                yield true;
            }
            default -> false;
        };
    }
}
