package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 滑块组件 - 数值区间选择
 */
public class SliderComponent extends BaseComponent {

    private int minValue = 0;
    private int maxValue = 100;
    private int currentValue = 50;
    private String label = "";
    private ThemeColors themeColors;
    private String fillColor = "";
    private String trackColor = "";

    public SliderComponent(int width) {
        super("Slider", width, 1);
    }

    public SliderComponent setRange(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
                markDirty();
        return this;
    }

    public SliderComponent setValue(int value) {
        this.currentValue = Math.max(minValue, Math.min(maxValue, value));
                markDirty();
        return this;
    }

    public int getValue() {
        return currentValue;
    }

    public SliderComponent setLabel(String label) {
        this.label = label;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public SliderComponent theme(ThemeColors colors) {
        this.themeColors = colors;
        if (colors != null) {
            this.fillColor = colors.accentFgAnsi();
            this.trackColor = colors.mutedFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        int trackWidth = width - 2;
        int fillWidth = (int) ((long) (currentValue - minValue) * trackWidth / (maxValue - minValue));

        // 标签
        if (!label.isEmpty()) {
            output.append(label).append(" ");
        }

        // 值显示
        output.append("[").append(fillColor);

        // 填充部分
        for (int i = 0; i < fillWidth; i++) {
            output.append("#");
        }

        // 轨道空白
        output.append(RESET).append(trackColor);
        for (int i = fillWidth; i < trackWidth; i++) {
            output.append("-");
        }
        output.append(RESET).append("] ").append(currentValue);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        int step = (maxValue - minValue) / 10;
        if (step < 1) step = 1;

        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT -> {
                currentValue = Math.max(minValue, currentValue - step);
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT -> {
                currentValue = Math.min(maxValue, currentValue + step);
                yield true;
            }
            case 'h' -> {
                currentValue = Math.max(minValue, currentValue - step);
                yield true;
            }
            case 'l' -> {
                currentValue = Math.min(maxValue, currentValue + step);
                yield true;
            }
            case '0' -> {
                currentValue = minValue;
                yield true;
            }
            case '$' -> {
                currentValue = maxValue;
                yield true;
            }
            default -> false;
        };
    }
}
