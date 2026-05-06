package com.cli.example.feature;

import com.cli.tui.component.ProgressRingComponent;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.theme.ThemeColors;
import com.cli.tui.input.KeyResolver;

/**
 * 环形进度功能 - 组合 ProgressRingComponent 组件
 */
public class ProgressRingFeature extends AnimatedFeatureAdapter {

    private final ProgressRingComponent ring;
    private boolean running = true;

    public ProgressRingFeature() {
        super("ProgressRing", "环形进度 - 圆环进度展示");
        this.ring = new ProgressRingComponent();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        ring.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ProgressRingComponent 环形进度组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 环形进度
        sb.append("  ").append(ring.render()).append("\n\n");

        // 状态
        sb.append("  ");
        sb.append(running ? colors.goodFgAnsi() : colors.mutedFgAnsi());
        sb.append(running ? "[●] Running" : "[○] Paused");
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    protected void animate() {
        if (running) {
            ring.setValue((ring.getValue() + 1) % 100);
        }
    }

    @Override
    public void handleKey(int key) {
        if (key == ' ') {
            running = !running;
        } else {
            ring.handleKey(key);
        }
    }

    @Override
    public void reset() {
        running = true;
        ring.setValue(0);
    }
}