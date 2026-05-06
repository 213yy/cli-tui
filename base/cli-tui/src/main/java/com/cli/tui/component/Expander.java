package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 可展开面板组件 - 单个独立折叠面板，类似 WinUI Expander
 *
 * 特性：
 * - 带 ▶/▼ 箭头图标和标题
 * - 可展开/折叠内容区
 * - 支持 String 内容或嵌套 Component
 * - 支持主题和边框风格自适应
 */
public class Expander extends BaseComponent {

    private String title = "";
    private String contentText = "";
    private Component contentComponent;
    private boolean expanded = false;
    private ThemeColors themeColors;

    public Expander(int width) {
        super("Expander", width, 3);
    }

    public Expander title(String title) {
        this.title = title;
        return this;
    }

    public Expander content(String content) {
        this.contentText = content;
        this.contentComponent = null;
        return this;
    }

    public Expander content(Component component) {
        this.contentComponent = component;
        this.contentText = "";
        return this;
    }

    public Expander expanded(boolean expanded) {
        this.expanded = expanded;
        return this;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public Expander theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String contentColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        int innerW = width - 2;

        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 标题行（始终显示）
        String arrow = expanded ? "▼ " : "▶ ";
        String arrowMuted = expanded ? "▽ " : "▷ ";
        int titleW = AnsiUtils.displayWidth(title);
        int arrowW = AnsiUtils.displayWidth(arrow);
        int pad = Math.max(0, innerW - 1 - arrowW - titleW);

        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(titleColor).append(arrow).append(title).append(AnsiEscapes.RESET);
        output.append(" ".repeat(pad));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        if (expanded) {
            // 标题与内容分隔线
            output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(AnsiEscapes.RESET).append("\n");

            // 内容区
            String[] lines = getContentLines(innerW - 2);
            for (String line : lines) {
                int lw = AnsiUtils.displayWidth(line);
                int linePad = Math.max(0, innerW - 1 - lw);
                output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
                output.append(contentColor).append(line).append(AnsiEscapes.RESET);
                output.append(" ".repeat(linePad));
                output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
            }
        }

        // 底部边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (key == ' ' || key == '\n' || key == '\r') {
            expanded = !expanded;
            return true;
        }
        return false;
    }

    private String[] getContentLines(int maxWidth) {
        if (contentComponent != null) {
            String rendered = contentComponent.render();
            String[] raw = rendered.split("\n", -1);
            java.util.List<String> result = new java.util.ArrayList<>();
            for (String line : raw) {
                // 去掉可能的 ANSI 序列计算宽度
                int dw = AnsiUtils.displayWidth(line);
                if (dw <= maxWidth) {
                    result.add(line);
                } else {
                    // 截断到可用宽度
                    result.add(AnsiUtils.truncateToWidth(line, maxWidth));
                }
            }
            return result.toArray(new String[0]);
        }

        if (contentText == null || contentText.isEmpty()) {
            return new String[]{""};
        }

        // 按换行分割，超长行截断
        String[] raw = contentText.split("\n", -1);
        java.util.List<String> result = new java.util.ArrayList<>();
        for (String line : raw) {
            while (AnsiUtils.displayWidth(line) > maxWidth) {
                String truncated = AnsiUtils.truncateToWidth(line, maxWidth);
                result.add(truncated);
                // 去掉已处理部分（需要考虑 ANSI 序列，简单处理：按字符截断）
                int cutPos = Math.min(maxWidth, line.length());
                line = line.substring(cutPos);
            }
            result.add(line);
        }
        return result.toArray(new String[0]);
    }
}
