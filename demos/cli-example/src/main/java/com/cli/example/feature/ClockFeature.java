package com.cli.example.feature;

import com.cli.tui.component.ClockComponent;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.theme.ThemeColors;
import com.cli.tui.input.KeyResolver;

import java.time.LocalDateTime;

/**
 * 时钟功能 - 组合 ClockComponent 组件
 */
public class ClockFeature extends AnimatedFeatureAdapter {

    private final ClockComponent clock;
    private int selectedField = 0;
    private boolean showSeconds = true;

    public ClockFeature() {
        super("Clock", "时钟 - 时间显示");
        this.clock = new ClockComponent();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ClockComponent 时钟组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 时钟组件
        clock.theme(colors);
        int clockW = 30;
        int xOff = (width - clockW) / 2;
        sb.append(" ".repeat(xOff)).append(clock.render()).append("\n\n");

        // 时区信息
        LocalDateTime now = LocalDateTime.now();
        sb.append(" ".repeat(xOff));
        sb.append(colors.mutedFgAnsi()).append("Timezone: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.infoFgAnsi()).append("UTC+").append(now.getHour() >= 8 ? "+8" : "+0").append(" (Beijing)").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        sb.append(" ".repeat(xOff));
        sb.append(colors.mutedFgAnsi()).append("Date: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append(now.toLocalDate().toString()).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 分隔线
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 状态
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Selected: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        String[] fields = {"Hours", "Minutes", "Seconds"};
        sb.append(colors.goodFgAnsi()).append(fields[selectedField]).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        sb.append(colors.mutedFgAnsi()).append("    Mode: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(showSeconds ? colors.infoFgAnsi() : colors.mutedFgAnsi());
        sb.append(showSeconds ? "Showing seconds" : "Hiding seconds").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    protected void animate() {
        // 时钟组件自动获取系统时间，无需额外动画
    }

    @Override
    public void handleKey(int key) {
        if (key == ' ') {
            showSeconds = !showSeconds;
        } else if (key == 'j' || key == KeyResolver.KEY_DOWN) {
            selectedField = (selectedField + 1) % 3;
        } else if (key == 'k' || key == KeyResolver.KEY_UP) {
            selectedField = (selectedField - 1 + 3) % 3;
        }
    }

    @Override
    public void reset() {
        selectedField = 0;
    }
}