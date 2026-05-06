package com.cli.example.feature;

import com.cli.tui.component.ProgressSliderComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 进度滑块功能 - 可拖动的进度条
 */
public class ProgressSliderFeature extends FeatureAdapter {

    private final ProgressSliderComponent slider;

    public ProgressSliderFeature() {
        super("ProgressSlider", "进度滑块 - 可调节进度");
        this.slider = new ProgressSliderComponent();
        this.component = slider;
        slider.setLabel("Progress").setValue(50);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        slider.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ProgressSliderComponent 进度滑块组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 滑块（保持合适宽度）
        slider.resize(Math.min(40, width), slider.getHeight());
        sb.append(slider.render()).append("\n\n");

        // 当前值
        sb.append(colors.accentFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前进度: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(slider.getValue()).append("%").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[←/→] 或 [H/L] 调节进度", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void reset() {
        slider.setValue(50);
    }
}