package com.cli.example.feature;

import com.cli.tui.component.MarqueeComponent;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 滚动字幕功能 - 横向滚动文本
 */
public class MarqueeFeature extends AnimatedFeatureAdapter {

    private final MarqueeComponent marquee;

    public MarqueeFeature() {
        super("Marquee", "滚动字幕 - 横向滚动文本");
        this.marquee = new MarqueeComponent();
        this.component = marquee;
        marquee.setText(" Welcome to CLI TUI Gallery - Press R to restart ").setSpeed(150);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        marquee.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("MarqueeComponent 滚动字幕组件演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 滚动字幕（根据可用宽度自适应）
        marquee.resize(Math.max(10, width - 4), marquee.getHeight());
        sb.append("  ").append(marquee.render()).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[R] 重置滚动", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    protected void animate() {
        marquee.tick();
    }

    @Override
    public void reset() {
        // 不重置滚动位置，保持用户观感
    }
}