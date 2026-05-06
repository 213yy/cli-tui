package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 分组框组件 - 带标题的边框容器（类似 Windows GroupBox）
 *
 * <p>顶部边框嵌入标题，中间包裹内容组件，底部闭合。
 * 支持通过 {@link #theme(ThemeColors)} 设置颜色，
 * 支持通过 {@link #setBorderStyle(com.cli.tui.theme.BorderStyle)} 切换边框风格。</p>
 */
public class GroupBox extends BaseComponent {

    private String title = "";
    private Component content;
    private ThemeColors themeColors;
    private String borderColor = "";

    /**
     * 构造分组框
     *
     * @param width  总宽度（包含边框）
     * @param height 总高度（包含边框，内容自适应时可作参考）
     */
    public GroupBox(int width, int height) {
        super("GroupBox", width, height);
    }

    /** 设置标题 */
    public GroupBox setTitle(String title) {
        this.title = title != null ? title : "";
                markDirty();
        return this;
    }

    public String getTitle() {
        return title;
    }

    /** 设置内部内容组件 */
    public GroupBox setContent(Component content) {
        this.content = content;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public GroupBox theme(ThemeColors colors) {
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

        int innerW = Math.max(0, width - 2);
        String hStr = String.valueOf(borderChars.horizontal());

        // ========== 顶部边框（嵌入标题）==========
        output.append(borderColor).append(borderChars.topLeft());
        if (innerW > 0) {
            if (!title.isEmpty()) {
                // 标题区域固定前缀：3格横线 + 1空格
                int prefix = 4;
                // 标题后可用的横线空间：innerW - prefix - 1(标题后空格) - titleLen
                int titleDisplayLen = AnsiUtils.displayWidth(title);
                int availableForTitle = innerW - prefix - 1;
                String displayTitle;
                if (titleDisplayLen > availableForTitle) {
                    displayTitle = AnsiUtils.truncateToWidth(title, availableForTitle);
                    titleDisplayLen = AnsiUtils.displayWidth(displayTitle);
                } else {
                    displayTitle = title;
                }
                int rightHCount = Math.max(0, innerW - prefix - 1 - titleDisplayLen);

                output.append(hStr.repeat(3)).append(" ");
                if (themeColors != null) {
                    output.append(themeColors.titleFgAnsi()).append(AnsiEscapes.BOLD);
                }
                output.append(displayTitle);
                if (themeColors != null) {
                    output.append(RESET).append(borderColor);
                }
                output.append(" ").append(hStr.repeat(rightHCount));
            } else {
                output.append(hStr.repeat(innerW));
            }
        }
        output.append(borderChars.topRight()).append(RESET).append("\n");

        // ========== 中间内容行 ==========
        if (content != null) {
            String[] contentLines = content.render().split("\n", -1);
            for (String line : contentLines) {
                String stripped = AnsiUtils.truncateToWidth(line, Math.max(0, innerW - 2));
                int pad = Math.max(0, innerW - 2 - AnsiUtils.displayWidth(stripped));
                output.append(borderColor).append(borderChars.vertical()).append(RESET);
                output.append(" ").append(stripped).append(" ".repeat(pad)).append(" ");
                output.append(borderColor).append(borderChars.vertical()).append(RESET);
                output.append("\n");
            }
        } else {
            // 无内容时按 height 填充空白行
            int contentH = Math.max(0, height - 2);
            for (int i = 0; i < contentH; i++) {
                output.append(borderColor).append(borderChars.vertical()).append(RESET);
                output.append(" ".repeat(innerW));
                output.append(borderColor).append(borderChars.vertical()).append(RESET);
                output.append("\n");
            }
        }

        // ========== 底部边框 ==========
        output.append(borderColor).append(borderChars.bottomLeft());
        output.append(hStr.repeat(innerW));
        output.append(borderChars.bottomRight()).append(RESET);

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
