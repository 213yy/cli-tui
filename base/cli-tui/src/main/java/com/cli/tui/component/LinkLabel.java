package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 链接标签组件 - 带下划线的可点击文本
 * 类似 Windows 的 LinkLabel 控件
 */
public class LinkLabel extends BaseComponent {

    private String text;
    private String url;
    private boolean hovered;
    private Runnable action;

    public LinkLabel(String text) {
        super("LinkLabel", text.length() + 4, 1);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
        resize(text.length() + 4, 1);
        markDirty();

    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url; markDirty();}

    public void setAction(Runnable action) {
        this.action = action; markDirty();}

    public void setHovered(boolean hovered) {
        this.hovered = hovered; markDirty();}

    public boolean isHovered() {
        return hovered;
    }

    /** 触发点击动作 */
    public void click() {
        if (action != null) {
            action.run();
        }
    }

    /** 链式设置主题 */
    public LinkLabel theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        boolean active = focused || hovered;

        if (active) {
            // 焦点/悬停状态：高亮背景 + 加粗 + 焦点指示器
            String bg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.BG_BLUE;
            String fg = themeColors != null ? themeColors.highlightFgBoldAnsi() : (AnsiEscapes.BOLD + AnsiEscapes.WHITE);
            output.append(bg).append(fg);
            output.append("> ").append(text).append(" <");
            output.append(AnsiEscapes.RESET);
        } else {
            // 正常状态：强调色/蓝色 + 下划线
            String fg = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.BLUE;
            output.append(fg).append(AnsiEscapes.UNDERLINE);
            output.append(text);
            output.append(AnsiEscapes.RESET);
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (!focused && !hovered) {
            return false;
        }

        return switch (key) {
            case '\n', '\r', ' ' -> {
                click();
                yield true;
            }
            default -> false;
        };
    }
}
