package com.cli.example.feature;

import com.cli.tui.component.ProgressBar;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.theme.ThemeColors;
import com.cli.tui.input.KeyResolver;

import java.util.ArrayList;
import java.util.List;

/**
 * 进度条功能 - 组合 ProgressBar 组件
 */
public class ProgressFeature extends AnimatedFeatureAdapter {

    private int value = 0;
    private boolean running = false;
    private final List<ProgressBar> bars = new ArrayList<>();

    public ProgressFeature() {
        super("Progress", "进度条 - 动画与状态显示");

        // 创建进度条
        bars.add(new ProgressBar(50, "CPU", ProgressBar.Style.BLOCK).setValue(45));
        bars.add(new ProgressBar(50, "Memory", ProgressBar.Style.BLOCK).setValue(67));
        bars.add(new ProgressBar(50, "Disk", ProgressBar.Style.BLOCK).setValue(45));
        bars.add(new ProgressBar(50, "Network", ProgressBar.Style.BLOCK).setValue(78));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题
        for (ProgressBar bar : bars) {
            bar.theme(colors);
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ProgressBar 进度条组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 渲染进度条
        for (int i = 0; i < bars.size(); i++) {
            ProgressBar bar = bars.get(i);
            int pct = switch (i) {
                case 0 -> 45 + (value % 20);
                case 1 -> 67 + (value % 10);
                case 2 -> 45;
                default -> 78 - (value % 15);
            };
            bar.setValue(pct);
            sb.append("  ").append(bar.render()).append("\n");
        }

        // 当前进度
        sb.append("\n");
        int barW = 50;
        sb.append(" ".repeat((width - barW) / 2)).append("[");
        int filled = (barW - 2) * value / 100;
        sb.append(colors.goodFgAnsi()).append("#".repeat(Math.max(0, filled)));
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, barW - 2 - filled)));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("] ").append(String.format("%3d%%", value));
        sb.append(running ? colors.goodFgAnsi() + " >" : colors.mutedFgAnsi() + " o");
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        // 状态
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText(running ? "[Running...]" : "[Paused]", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[Space] Start/Pause  [j/k] Adjust  [R] Reset", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    protected void animate() {
        if (running && value < 100) {
            value = Math.min(100, value + 1);
            if (value >= 100) running = false;
        }
    }

    @Override
    public void handleKey(int key) {
        if (key == ' ') {
            running = !running;
        } else if (key == KeyResolver.KEY_UP || key == 'k') {
            if (!running) value = Math.min(100, value + 5);
        } else if (key == KeyResolver.KEY_DOWN || key == 'j') {
            if (!running) value = Math.max(0, value - 5);
        } else if (key == 'r' || key == 'R') {
            value = 0;
            running = false;
        }
    }

    @Override
    public void reset() {
        value = 0;
        running = false;
    }
}