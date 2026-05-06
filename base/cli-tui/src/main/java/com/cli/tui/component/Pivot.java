package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 枢轴视图组件 - Tab 的变体，更适合窄屏
 *
 * 特性：
 * - 类似 UWP Pivot 控件
 * - 选中项带下划线/高亮
 * - 支持头部标题
 * - 内容区跟随选中项变化
 */
public class Pivot extends BaseComponent {

    public static class PivotItem {
        String header;
        String content;

        public PivotItem(String header, String content) {
            this.header = header;
            this.content = content;
        }
    }

    private final List<PivotItem> items = new ArrayList<>();
    private int selectedIndex = 0;
    private String header = "";
    private ThemeColors themeColors;

    public Pivot(int width, int height) {
        super("Pivot", width, height);
    }

    public Pivot addItem(String header, String content) {
        items.add(new PivotItem(header, content));
                markDirty();
        return this;
    }

    public Pivot header(String header) {
        this.header = header;
        return this;
    }

    public Pivot theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String muted = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String reset = AnsiEscapes.RESET;
        int innerW = width - 2;

        // 顶边框
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset).append("\n");

        // 总标题行
        if (!header.isEmpty()) {
            output.append(borderColor).append(borderChars.vertical()).append(reset);
            output.append(titleColor).append(AnsiEscapes.BOLD).append(" ").append(header).append(reset);
            int pad = Math.max(0, innerW - 1 - AnsiUtils.displayWidth(header));
            output.append(" ".repeat(pad));
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");

            // 分隔线
            output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(reset).append("\n");
        }

        // Tab 头部行
        output.append(borderColor).append(borderChars.vertical()).append(reset);
        int headerUsed = 0;
        for (int i = 0; i < items.size(); i++) {
            String tabText = " " + items.get(i).header + " ";
            int tw = AnsiUtils.displayWidth(tabText);
            if (headerUsed + tw > innerW - 1 && i > 0) break;

            if (i > 0) {
                output.append(muted).append("│").append(reset);
                headerUsed += 1;
            }

            if (i == selectedIndex) {
                output.append(accent).append(AnsiEscapes.BOLD).append(AnsiEscapes.UNDERLINE).append(tabText).append(reset);
            } else {
                output.append(fg).append(tabText).append(reset);
            }
            headerUsed += tw;
        }
        if (headerUsed < innerW) {
            output.append(" ".repeat(innerW - headerUsed));
        }
        output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");

        // 选中线
        output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(reset).append("\n");

        // 内容区
        String content = items.isEmpty() ? "" : items.get(selectedIndex).content;
        String[] lines = content.split("\n", -1);
        int contentH = Math.max(1, height - (header.isEmpty() ? 5 : 6));
        for (int i = 0; i < contentH; i++) {
            output.append(borderColor).append(borderChars.vertical()).append(reset);
            if (i < lines.length) {
                String line = lines[i];
                int lw = AnsiUtils.displayWidth(line);
                int pad = Math.max(0, innerW - 2 - lw);
                output.append(" ").append(fg).append(line).append(reset);
                output.append(" ".repeat(pad + 1));
            } else {
                output.append(" ".repeat(innerW));
            }
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (key == KeyResolver.KEY_LEFT || key == 'h') {
            selectedIndex = Math.max(0, selectedIndex - 1);
            markDirty();
            return true;
        } else if (key == KeyResolver.KEY_RIGHT || key == 'l') {
            selectedIndex = Math.min(items.size() - 1, selectedIndex + 1);
            markDirty();
            return true;
        }
        return false;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }
}
