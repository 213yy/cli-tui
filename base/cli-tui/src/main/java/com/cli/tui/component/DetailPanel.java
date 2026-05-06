package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 全屏详情面板组件
 * 标题 + Feature 渲染内容 + 快捷键提示
 */
@Deprecated
public class DetailPanel extends BaseComponent {

    private String title = "";
    private String description = "";
    private String content = "";
    private String keyHint = "";
    private ThemeColors themeColors;

    public DetailPanel(int width, int height) {
        super("DetailPanel", width, height);
    }

    public DetailPanel theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public DetailPanel setContent(String title, String description, String content, String keyHint) {
        this.title = title != null ? title : "";
        this.description = description != null ? description : "";
        this.content = content != null ? content : "";
        this.keyHint = keyHint != null ? keyHint : "";
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 184, 77);
        String descColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(160, 160, 160);
        String hintColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String reset = AnsiEscapes.RESET;

        int innerW = width - 2;
        String hStr = String.valueOf(borderChars.horizontal());

        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft()).append(hStr.repeat(innerW)).append(borderChars.topRight()).append(reset).append("\n");

        // 标题行：名称 + 描述 + ESC 提示
        String titleText = " " + title;
        if (!description.isEmpty()) titleText += " - " + description;
        String escText = "ESC Back ";
        int escW = escText.length();
        int titleW = AnsiUtils.displayWidth(titleText);
        int titlePad = Math.max(0, innerW - titleW - escW);

        output.append(borderColor).append(borderChars.vertical()).append(reset);
        output.append(titleColor).append(AnsiEscapes.BOLD).append(titleText).append(reset);
        output.append(" ".repeat(titlePad));
        output.append(hintColor).append(escText).append(reset);
        output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");

        // 分隔线
        output.append(borderColor).append(borderChars.tRight()).append(hStr.repeat(innerW)).append(borderChars.tLeft()).append(reset).append("\n");

        // 内容区
        int contentH = height - 4; // 顶边框+标题+分隔线+底边框
        if (contentH < 1) contentH = 1;

        String[] lines = content.split("\n", -1);
        for (int i = 0; i < contentH; i++) {
            output.append(borderColor).append(borderChars.vertical()).append(reset);
            if (i < lines.length) {
                String line = lines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > innerW) {
                    output.append(AnsiUtils.truncateToWidth(line, innerW));
                } else {
                    output.append(line);
                    output.append(" ".repeat(innerW - lineW));
                }
            } else {
                output.append(" ".repeat(innerW));
            }
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底部边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(hStr.repeat(innerW)).append(borderChars.bottomRight()).append(reset);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false; // 按键由 GalleryApp 转发给 Feature
    }
}
