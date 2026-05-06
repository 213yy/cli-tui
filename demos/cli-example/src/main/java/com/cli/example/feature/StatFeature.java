package com.cli.example.feature;

import com.cli.tui.component.StatComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 统计数据功能 - KPI指标展示
 */
public class StatFeature extends FeatureAdapter {

    private final StatComponent stat;

    public StatFeature() {
        super("Stat", "统计 - KPI指标卡片");
        this.stat = new StatComponent("Total Users", "12,345");
        stat.setTrend("+8.2%");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        stat.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("StatComponent 统计指标组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 统计卡片（保持合适宽度）
        stat.resize(Math.min(25, width), stat.getHeight());
        sb.append(stat.render()).append("\n\n");

        // 趋势说明
        sb.append(colors.goodFgAnsi()).append("  上升").append(com.cli.tui.core.AnsiEscapes.RESET).append("  ");
        sb.append(colors.warningFgAnsi()).append("  下降").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        stat.handleKey(key);
    }

    @Override
    public void reset() {
        // StatComponent 没有 setter 方法，需要重建
    }
}
