package com.cli.example.feature;

import com.cli.tui.component.StepsComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 步骤指示器功能 - 显示进度步骤
 */
public class StepsFeature extends FeatureAdapter {

    private final StepsComponent steps;

    public StepsFeature() {
        super("Steps", "步骤 - 进度指示器");
        this.steps = new StepsComponent();
        steps.setSteps(new String[]{"Setup", "Config", "Deploy", "Verify"});
        this.component = steps;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        steps.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题（使用传入的 width，不额外减 2）
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("StepsComponent 步骤指示器演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 步骤指示器（保持合适宽度）
        steps.resize(Math.min(50, width), steps.getHeight());
        sb.append(steps.render()).append("\n\n");

        // 当前状态
        sb.append(colors.accentFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前步骤: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(steps.getCurrentStep() + 1).append("/").append(4).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[←/→] 或 [H/L] 切换步骤", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void reset() {
        steps.setCurrentStep(0);
    }
}