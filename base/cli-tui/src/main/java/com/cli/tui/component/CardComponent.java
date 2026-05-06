package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.Arrays;

/**
 * 卡片组件 - 信息聚合展示
 */
public class CardComponent extends BaseComponent {

    private String title = "";
    private Component content;
    private String footer = "";
    private ThemeColors themeColors;
    private String borderColor = "";

    public CardComponent(int width, int height) {
        super("Card", width, height);
    }

    public CardComponent setTitle(String title) {
        this.title = title;
                markDirty();
        return this;
    }

    public String getTitle() {
        return title;
    }

    public CardComponent setContent(Component content) {
        this.content = content;
                markDirty();
        return this;
    }

    public CardComponent setFooter(String footer) {
        this.footer = footer;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public CardComponent theme(ThemeColors colors) {
        this.themeColors = colors;
        if (colors != null) {
            this.borderColor = colors.borderFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        int innerW = width - 2;

        String hStr = String.valueOf(borderChars.horizontal());
        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft()).append(hStr.repeat(innerW)).append(borderChars.topRight()).append(RESET).append("\n");

        // 标题行
        if (!title.isEmpty()) {
            output.append(borderColor).append(borderChars.vertical()).append(RESET).append(" ");
            output.append(themeColors != null ? themeColors.titleFgAnsi() : "").append(AnsiEscapes.BOLD);
            output.append(AnsiUtils.centerText(title, innerW - 2));
            output.append(RESET).append(" ");
            output.append(borderColor).append(borderChars.vertical()).append(RESET).append("\n");

            // 标题分隔线
            output.append(borderColor).append(borderChars.tRight()).append(hStr.repeat(innerW)).append(borderChars.tLeft()).append(RESET).append("\n");
        }

        // 内容区（支持多行，每行单独包装边框）
        if (content != null) {
            String[] contentLines = content.render().split("\n", -1);
            for (String line : contentLines) {
                String stripped = AnsiUtils.truncateToWidth(line, innerW - 2);
                int pad = Math.max(0, innerW - 2 - AnsiUtils.displayWidth(stripped));
                output.append(borderColor).append(borderChars.vertical()).append(RESET).append(" ");
                output.append(stripped).append(" ".repeat(pad));
                output.append(" ").append(borderColor).append(borderChars.vertical()).append(RESET).append("\n");
            }
        }

        // 底部边框 / 页脚
        if (!footer.isEmpty()) {
            output.append(borderColor).append(borderChars.tRight()).append(hStr.repeat(innerW)).append(borderChars.tLeft()).append(RESET).append("\n");

            output.append(borderColor).append(borderChars.vertical()).append(RESET).append(" ");
            output.append(themeColors != null ? themeColors.mutedFgAnsi() : "");
            output.append(AnsiUtils.centerText(footer, innerW - 2));
            output.append(RESET).append(" ");
            output.append(borderColor).append(borderChars.vertical()).append(RESET).append("\n");
        }
        output.append(borderColor).append(borderChars.bottomLeft()).append(hStr.repeat(innerW)).append(borderChars.bottomRight()).append(RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (content != null) {
            return content.handleKey(key);
        }
        return false;
    }
}
