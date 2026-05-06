package com.cli.example.feature;

import com.cli.tui.component.TimerComponent;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 计时器功能 - 秒表计时器
 */
public class TimerFeature extends AnimatedFeatureAdapter {

    private final TimerComponent timer;

    public TimerFeature() {
        super("Timer", "计时器 - 秒表功能");
        this.timer = new TimerComponent();
        this.component = timer;
        timer.setLabel("Timer");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        timer.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TimerComponent 计时器组件演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 计时器（保持合适宽度）
        timer.resize(Math.min(30, width), timer.getHeight());
        sb.append(timer.render()).append("\n\n");

        // 状态提示
        String status = timer.isRunning() ? "运行中..." : "已停止";
        sb.append(colors.accentFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("状态: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(status).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[S] 开始/停止  [R] 重置", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    protected void animate() {
        timer.tick();
    }

    @Override
    public void reset() {
        timer.resetTimer();
    }
}