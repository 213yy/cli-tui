package com.cli.example.feature;

import com.cli.tui.component.CounterComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 计数器功能 - 带加减按钮的计数器
 */
public class CounterFeature extends FeatureAdapter {

    private final CounterComponent counter;

    public CounterFeature() {
        super("Counter", "计数器 - 加减计数");
        this.counter = new CounterComponent();
        this.component = counter;
        counter.setLabel("Counter").setRange(0, 9999).setStep(10);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        counter.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("CounterComponent 计数器组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 计数器（保持合适宽度）
        counter.resize(Math.min(20, width), counter.getHeight());
        sb.append(counter.render()).append("\n\n");

        // 当前值
        sb.append(colors.accentFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前值: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(counter.getValue()).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[+/-] 增减  [R] 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        counter.handleKey(key);
    }

    @Override
    public void reset() {
        counter.setValue(0);
    }
}