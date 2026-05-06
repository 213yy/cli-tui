package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 标题栏组件（无边框）
 */
public class TitleBar extends BaseComponent {

    private String title;
    private String leftInfo = "";
    private String rightInfo = "";
    private ThemeColors themeColors;

    public TitleBar(String title, int width) {
        super("TitleBar", width, 1);
        this.title = title;
    }

    public TitleBar setTitle(String title) {
        this.title = title;
                markDirty();
        return this;
    }

    public TitleBar setLeftInfo(String leftInfo) {
        this.leftInfo = leftInfo;
                markDirty();
        return this;
    }

    public TitleBar setRightInfo(String rightInfo) {
        this.rightInfo = rightInfo;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public TitleBar theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String titleColor = (themeColors != null) ? themeColors.titleFgAnsi() + AnsiEscapes.BOLD : AnsiEscapes.BOLD;

        // 计算标题占用宽度
        int titleDisplayW = AnsiUtils.displayWidth(title);
        int leftInfoW = leftInfo.isEmpty() ? 0 : AnsiUtils.displayWidth(leftInfo) + 4;
        int rightInfoW = rightInfo.isEmpty() ? 0 : AnsiUtils.displayWidth(rightInfo) + 4;
        int separatorNeeded = width - leftInfoW - titleDisplayW - rightInfoW - 2;
        int leftSepW = Math.max(0, separatorNeeded / 2);
        int rightSepW = Math.max(0, separatorNeeded - leftSepW);

        if (!leftInfo.isEmpty()) {
            output.append("[ ").append(leftInfo).append(" ]");
        } else {
            output.append(" ".repeat(leftSepW));
        }
        output.append(" ");
        output.append(titleColor).append(title).append(RESET);
        output.append(" ");
        if (!rightInfo.isEmpty()) {
            output.append("[ ").append(rightInfo).append(" ]");
        } else {
            output.append(" ".repeat(rightSepW));
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
