package com.cli.example.feature;

import com.cli.tui.component.SpinnerComponent;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.theme.ThemeColors;
import com.cli.tui.input.KeyResolver;

/**
 * 旋转动画功能 - 组合 SpinnerComponent 组件
 */
public class SpinnerFeature extends AnimatedFeatureAdapter {

    private final SpinnerComponent spinner;
    private int spinnerStyle = 0;

    public SpinnerFeature() {
        super("Spinner", "加载动画 - 加载状态展示");
        this.spinner = new SpinnerComponent();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("SpinnerComponent 加载动画演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 加载动画
        spinner.theme(colors);
        sb.append("  ").append(colors.accentFgAnsi()).append("[").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(spinner.render()).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append("]").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  ").append(colors.fgAnsi()).append("Loading...").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 切换样式", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    protected void animate() {
        spinner.tick();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == KeyResolver.KEY_DOWN) {
            spinnerStyle = (spinnerStyle + 1) % 3;
            if (spinnerStyle == 1) {
                spinner.setFrames(new String[]{">>>", ">>>", ">>>", ">>>"});
            } else if (spinnerStyle == 2) {
                spinner.setFrames(new String[]{"◐", "◓", "◑", "◒"});
            } else {
                spinner.setFrames(new String[]{"|", "/", "-", "\\"});
            }
        } else if (key == 'k' || key == KeyResolver.KEY_UP) {
            spinnerStyle = (spinnerStyle - 1 + 3) % 3;
        }
    }

    @Override
    public void reset() {
        spinnerStyle = 0;
        spinner.setFrames(new String[]{"|", "/", "-", "\\"});
    }
}