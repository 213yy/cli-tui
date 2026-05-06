package com.cli.tui.component;

import com.cli.tui.theme.ThemeColors;

/**
 * 文本组件 - 纯文本展示
 */
public class TextComponent extends BaseComponent {

    private String text = "";
    private ThemeColors themeColors;

    public TextComponent(String text) {
        super("Text", 0, 0);
        this.text = text;
    }

    public TextComponent(int width, int height, String text) {
        super("Text", width, height);
        this.text = text;
    }

    public TextComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        output.append(text);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}