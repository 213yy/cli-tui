package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 计时器组件 - 秒表功能
 */
public class TimerComponent extends BaseComponent {

    private long elapsedMs = 0;      // 经过的毫秒
    private long startTime = 0;      // 开始时间戳
    private boolean running = false;
    private String label = "Timer";
    private ThemeColors themeColors;

    public TimerComponent() {
        super("Timer", 30, 4);
    }

    public TimerComponent setLabel(String label) {
        this.label = label;
                markDirty();
        return this;
    }

    public TimerComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public void start() {
        if (!running) {
            startTime = System.currentTimeMillis() - elapsedMs;
            running = true;
        }
    }

    public void stop() {
        if (running) {
            elapsedMs = System.currentTimeMillis() - startTime;
            running = false;
        }
    }

    public void resetTimer() {
        elapsedMs = 0;
        startTime = 0;
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public void tick() {
        if (running) {
            elapsedMs = System.currentTimeMillis() - startTime;
        }
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String fgColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.WHITE;
        String accentColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        // 格式化时间
        long totalSeconds = elapsedMs / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        long millis = (elapsedMs % 1000) / 100;

        String timeStr = String.format("%02d:%02d:%02d.%d", hours, minutes, seconds, millis);
        String status = running ? "[RUN]" : "[STOP]";

        int innerW = width - 2;

        // 标签行
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(mutedColor).append(label).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - AnsiUtils.displayWidth(label) - 1)));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 时间显示行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(accentColor).append(AnsiEscapes.BOLD).append(timeStr).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - AnsiUtils.displayWidth(timeStr) - 1)));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 状态行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(running ? themeColors.goodFgAnsi() : mutedColor).append(status).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, innerW - AnsiUtils.displayWidth(status) - 1)));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 底部
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case 's', 'S' -> {
                if (running) stop(); else start();
                yield true;
            }
            case 'r', 'R' -> {
                reset();
                yield true;
            }
            default -> false;
        };
    }
}