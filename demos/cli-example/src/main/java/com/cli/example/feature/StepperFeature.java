package com.cli.example.feature;

import com.cli.tui.component.StepperComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 步骤指示器功能 - 多步骤流程
 */
public class StepperFeature extends FeatureAdapter {

    private final StepperComponent stepper;

    public StepperFeature() {
        super("Stepper", "步骤条 - 分步流程");
        this.stepper = new StepperComponent("Step");
        stepper.setRange(0, 4);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        stepper.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("StepperComponent 步骤指示器演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 步骤指示器
        sb.append("  ").append(stepper.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        stepper.handleKey(key);
    }

    @Override
    public void reset() {
        stepper.setValue(0);
    }
}
