package com.cli.example.feature;

import com.cli.tui.component.Pivot;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 枢轴视图功能 - Pivot 组件演示
 */
public class PivotFeature extends FeatureAdapter {

    private final Pivot pivot;

    public PivotFeature() {
        super("Pivot", "枢轴视图 - Tab 的窄屏变体");
        this.pivot = new Pivot(50, 10);
        pivot.header("设置面板")
             .addItem("常规", "主题：暗色\n语言：简体中文\n启动时：恢复上次会话")
             .addItem("显示", "字体大小：14px\n行高：1.5\n缩放：100%")
             .addItem("高级", "硬件加速：开启\n平滑滚动：开启\n动画效果：开启");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        pivot.theme(colors);
        pivot.resize(Math.min(50, Math.max(30, width - 4)), Math.min(10, height - 4));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Pivot 枢轴视图演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("← →: 切换标签", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(pivot.render()).append("\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        pivot.handleKey(key);
    }
}
