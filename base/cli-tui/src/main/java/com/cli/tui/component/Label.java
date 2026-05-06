package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 标签组件 - 显示文本
 */
public class Label extends BaseComponent {

    private String text;
    private boolean showBorder = false;

    public Label(String text) {
        super("Label", text.length(), 1);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
        resize(text.length(), 1);
        markDirty();

    }

    public void setShowBorder(boolean show) {
        this.showBorder = show; markDirty();}

    public Label theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        if (showBorder) {
            String borderC = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(100, 100, 100);
            output.append(borderC).append("[").append(AnsiEscapes.RESET);
            output.append(text);
            output.append(borderC).append("]").append(AnsiEscapes.RESET);
        } else {
            output.append(text);
        }

        return output.toString();
    }
}
