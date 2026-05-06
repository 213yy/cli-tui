package com.cli.example.feature;

import com.cli.tui.component.SliderComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 滑块功能 - 组合 SliderComponent 组件
 */
public class SliderFeature extends FeatureAdapter {

    private final SliderComponent volumeSlider;
    private final SliderComponent brightnessSlider;
    private final SliderComponent contrastSlider;
    private int selectedSlider = 0;

    public SliderFeature() {
        super("Slider", "滑块 - 数值区间选择");

        // 创建滑块组件
        this.volumeSlider = new SliderComponent(40).setRange(0, 100).setValue(50).setLabel("Volume 音量");
        this.brightnessSlider = new SliderComponent(40).setRange(0, 100).setValue(75).setLabel("Brightness 亮度");
        this.contrastSlider = new SliderComponent(40).setRange(0, 100).setValue(60).setLabel("Contrast 对比度");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题
        volumeSlider.theme(colors);
        brightnessSlider.theme(colors);
        contrastSlider.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("SliderComponent 滑块组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 滑块
        renderSlider(sb, colors, volumeSlider, selectedSlider == 0);
        sb.append("\n");
        renderSlider(sb, colors, brightnessSlider, selectedSlider == 1);
        sb.append("\n");
        renderSlider(sb, colors, contrastSlider, selectedSlider == 2);
        sb.append("\n");

        // 数值显示
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append("  ");
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前值: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append("Volume=").append(volumeSlider.getValue());
        sb.append(colors.fgAnsi()).append(", ");
        sb.append(colors.infoFgAnsi()).append("Brightness=").append(brightnessSlider.getValue());
        sb.append(colors.fgAnsi()).append(", ");
        sb.append(colors.warningFgAnsi()).append("Contrast=").append(contrastSlider.getValue());
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 切换滑块  [h/l] 调整数值  [Home/End] 最小/最大", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    private void renderSlider(StringBuilder sb, ThemeColors colors, SliderComponent slider, boolean isSelected) {
        sb.append("  ");
        if (isSelected) {
            sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi()).append("> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        } else {
            sb.append(colors.mutedFgAnsi()).append("o ").append(com.cli.tui.core.AnsiEscapes.RESET);
        }
        sb.append(slider.render());
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedSlider = (selectedSlider + 1) % 3;
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedSlider = (selectedSlider - 1 + 3) % 3;
        } else if (key == 'h' || key == com.cli.tui.input.KeyResolver.KEY_LEFT) {
            getCurrentSlider().handleKey(key);
        } else if (key == 'l' || key == com.cli.tui.input.KeyResolver.KEY_RIGHT) {
            getCurrentSlider().handleKey(key);
        } else if (key == com.cli.tui.input.KeyResolver.KEY_HOME) {
            getCurrentSlider().handleKey(key);
        } else if (key == com.cli.tui.input.KeyResolver.KEY_END) {
            getCurrentSlider().handleKey(key);
        }
    }

    private SliderComponent getCurrentSlider() {
        return switch (selectedSlider) {
            case 0 -> volumeSlider;
            case 1 -> brightnessSlider;
            default -> contrastSlider;
        };
    }

    @Override
    public void reset() {
        volumeSlider.setValue(50);
        brightnessSlider.setValue(75);
        contrastSlider.setValue(60);
        selectedSlider = 0;
    }
}