package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 迷你预览面板组件
 * 右侧显示选中组件的标题、描述和缩小版 Demo
 */
public class MiniPreview extends BaseComponent {

    private String title = "";
    private String description = "";
    private String demoContent = "";
    private ThemeColors themeColors;

    public MiniPreview(int width, int height) {
        super("MiniPreview", width, height);
    }

    public MiniPreview theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public MiniPreview setContent(String title, String description, String demoContent) {
        this.title = title != null ? title : "";
        this.description = description != null ? description : "";
        this.demoContent = demoContent != null ? demoContent : "";
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 184, 77);
        String descColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(160, 160, 160);
        String reset = AnsiEscapes.RESET;

        int innerW = width - 2;

        // 标题
        String titleLine = AnsiUtils.truncateToWidth(title, innerW);
        int titlePad = Math.max(0, innerW - AnsiUtils.displayWidth(titleLine));

        // 描述
        String descLine = AnsiUtils.truncateToWidth(description, innerW);
        int descPad = Math.max(0, innerW - AnsiUtils.displayWidth(descLine));

        // 分隔线
        String separator = String.valueOf(borderChars.horizontal()).repeat(innerW);

        output.append(titleColor).append(AnsiEscapes.BOLD).append(titleLine).append(reset);
        output.append(" ".repeat(titlePad)).append("\n");

        output.append(descColor).append(descLine).append(reset);
        output.append(" ".repeat(descPad)).append("\n");

        output.append(borderColor).append(separator).append(reset).append("\n");

        // Demo 内容
        if (!demoContent.isEmpty()) {
            String[] lines = demoContent.split("\n", -1);
            int availableLines = height - 4; // 标题+描述+分隔线+底部提示
            for (int i = 0; i < Math.min(lines.length, availableLines); i++) {
                String line = lines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > innerW) {
                    output.append(AnsiUtils.truncateToWidth(line, innerW));
                } else {
                    output.append(line);
                    output.append(" ".repeat(innerW - lineW));
                }
                if (i < Math.min(lines.length, availableLines) - 1) {
                    output.append("\n");
                }
            }
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false; // 只读，不处理按键
    }
}
