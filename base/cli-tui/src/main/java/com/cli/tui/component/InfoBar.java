package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 信息条组件 - 类似 Win11 InfoBar，轻量非阻断式消息提示
 */
public class InfoBar extends BaseComponent {

    public enum Severity {
        INFO, SUCCESS, WARNING, ERROR
    }

    private Severity severity = Severity.INFO;
    private String message = "";
    private String title = "";
    private boolean closable = false;
    private boolean closed = false;
    private ThemeColors themeColors;

    public InfoBar(int width) {
        super("InfoBar", width, 2);
    }

    public InfoBar severity(Severity severity) {
        this.severity = severity;
        return this;
    }

    public InfoBar message(String message) {
        this.message = message;
        return this;
    }

    public InfoBar title(String title) {
        this.title = title;
        return this;
    }

    public InfoBar closable(boolean closable) {
        this.closable = closable;
        return this;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed; markDirty();}

    public InfoBar theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        if (closed) return "";

        output.setLength(0);
        String color = getColor();
        String icon = getIcon();
        String bg = getBgColor();
        int innerW = width - 2;

        // 计算内容行数
        String displayText = title.isEmpty() ? message : title + ": " + message;
        int textW = AnsiUtils.displayWidth(displayText);
        int linesNeeded = 1;
        if (textW > innerW - 4) {
            linesNeeded = Math.max(1, (textW + innerW - 5) / (innerW - 4));
        }
        int contentH = title.isEmpty() ? linesNeeded : Math.max(2, linesNeeded + 1);

        // 顶边框（用 severity 颜色）
        output.append(color).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 图标列宽度
        String iconCol = " " + icon + " ";
        int iconColW = AnsiUtils.displayWidth(iconCol);
        int textAreaW = innerW - iconColW;

        if (!title.isEmpty()) {
            // 标题行
            String titleLine = AnsiEscapes.BOLD + title + AnsiEscapes.RESET;
            int tw = AnsiUtils.displayWidth(title);
            output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(iconCol);
            output.append(color).append(titleLine).append(AnsiEscapes.RESET);
            output.append(" ".repeat(Math.max(0, textAreaW - tw)));
            output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

            // 消息行（缩进对齐标题）
            output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(" ".repeat(iconColW));
            String[] msgLines = wrapText(message, textAreaW);
            for (int i = 0; i < msgLines.length; i++) {
                if (i > 0) {
                    output.append("\n").append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET);
                    output.append(" ".repeat(iconColW));
                }
                output.append(msgLines[i]);
                int lw = AnsiUtils.displayWidth(msgLines[i]);
                output.append(" ".repeat(Math.max(0, textAreaW - lw)));
                output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            }
        } else {
            // 无标题：图标 + 消息
            String[] msgLines = wrapText(message, textAreaW);
            for (int i = 0; i < msgLines.length; i++) {
                if (i > 0) {
                    output.append("\n");
                }
                output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET);
                output.append(i == 0 ? iconCol : " ".repeat(iconColW));
                output.append(msgLines[i]);
                int lw = AnsiUtils.displayWidth(msgLines[i]);
                output.append(" ".repeat(Math.max(0, textAreaW - lw)));
                output.append(color).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            }
        }

        output.append("\n");
        output.append(color).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (closable && (key == 'x' || key == 'X' || key == 27)) {
            closed = true;
            return true;
        }
        return false;
    }

    private String[] wrapText(String text, int maxWidth) {
        if (text == null || text.isEmpty()) return new String[]{""};
        int dw = AnsiUtils.displayWidth(text);
        if (dw <= maxWidth) return new String[]{text};

        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        int currentW = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int cw = (c >= 0x4e00 && c <= 0x9fff) ? 2 : 1;
            if (currentW + cw > maxWidth && currentW > 0) {
                lines.add(current.toString());
                current.setLength(0);
                currentW = 0;
            }
            current.append(c);
            currentW += cw;
        }
        if (current.length() > 0) lines.add(current.toString());
        return lines.toArray(new String[0]);
    }

    private String getColor() {
        if (themeColors == null) {
            return switch (severity) {
                case SUCCESS -> AnsiEscapes.fg256(34, 181, 85);
                case WARNING -> AnsiEscapes.fg256(255, 184, 77);
                case ERROR -> AnsiEscapes.fg256(255, 68, 68);
                case INFO -> AnsiEscapes.fg256(68, 181, 255);
            };
        }
        return switch (severity) {
            case SUCCESS -> themeColors.goodFgAnsi();
            case WARNING -> themeColors.warningFgAnsi();
            case ERROR -> themeColors.errorFgAnsi();
            case INFO -> themeColors.infoFgAnsi();
        };
    }

    private String getBgColor() {
        // 背景色（淡色）
        return switch (severity) {
            case SUCCESS -> AnsiEscapes.bg256(34, 80, 40);
            case WARNING -> AnsiEscapes.bg256(80, 60, 20);
            case ERROR -> AnsiEscapes.bg256(80, 30, 30);
            case INFO -> AnsiEscapes.bg256(20, 60, 90);
        };
    }

    private String getIcon() {
        return switch (severity) {
            case SUCCESS -> "✓";
            case WARNING -> "⚠";
            case ERROR -> "✗";
            case INFO -> "ℹ";
        };
    }
}
