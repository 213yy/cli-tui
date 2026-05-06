package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 状态指示器组件 - 类似 Windows 设备管理器状态圆点
 *
 * 特性：
 * - 在线/离线/忙碌/警告/错误 等多种状态
 * - 支持带标签文本
 * - 圆点 + 颜色标识
 */
public class StatusIndicator extends BaseComponent {

    public enum Status {
        ONLINE,      // 在线 - 绿色
        OFFLINE,     // 离线 - 灰色
        BUSY,        // 忙碌 - 橙色
        WARNING,     // 警告 - 黄色
        ERROR,       // 错误 - 红色
        INFO         // 信息 - 蓝色
    }

    private Status status = Status.OFFLINE;
    private String label = "";
    private ThemeColors themeColors;

    public StatusIndicator() {
        super("StatusIndicator", 12, 1);
    }

    public StatusIndicator status(Status status) {
        this.status = status;
        return this;
    }

    public Status getStatus() {
        return status;
    }

    public StatusIndicator label(String label) {
        this.label = label;
        return this;
    }

    public StatusIndicator theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = getColor();
        String dot = "●";
        int labelW = AnsiUtils.displayWidth(label);
        int totalW = 2 + labelW + (label.isEmpty() ? 0 : 1);

        output.append(color).append(dot).append(AnsiEscapes.RESET);
        if (!label.isEmpty()) {
            output.append(" ").append(label);
        }

        // 填充到目标宽度
        if (totalW < width) {
            output.append(" ".repeat(width - totalW));
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }

    private String getColor() {
        if (themeColors != null) {
            return switch (status) {
                case ONLINE -> themeColors.goodFgAnsi();
                case OFFLINE -> themeColors.mutedFgAnsi();
                case BUSY -> themeColors.warningFgAnsi();
                case WARNING -> themeColors.warningFgAnsi();
                case ERROR -> themeColors.errorFgAnsi();
                case INFO -> themeColors.infoFgAnsi();
            };
        }
        return switch (status) {
            case ONLINE -> AnsiEscapes.fg256(34, 181, 85);
            case OFFLINE -> AnsiEscapes.fg256(128, 128, 128);
            case BUSY -> AnsiEscapes.fg256(255, 140, 66);
            case WARNING -> AnsiEscapes.fg256(255, 184, 77);
            case ERROR -> AnsiEscapes.fg256(255, 68, 68);
            case INFO -> AnsiEscapes.fg256(68, 181, 255);
        };
    }
}
