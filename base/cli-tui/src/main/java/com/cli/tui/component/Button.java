package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 按钮组件
 */
public class Button extends BaseComponent {

    private String label;
    private Runnable action;

    public Button(String label) {
        super("Button", label.length() + 4, 1);
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public void setAction(Runnable action) {
        this.action = action; markDirty();}

    public void click() {
        if (action != null) {
            action.run();
        }
    }

    public Button theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String btnStr;
        if (focused) {
            btnStr = "[" + AnsiEscapes.BOLD + label + AnsiEscapes.RESET + "]";
        } else {
            btnStr = "[" + label + "]";
        }

        output.append(btnStr);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (!focused) return false;

        return switch (key) {
            case '\n', '\r', ' ' -> {
                click();
                yield true;
            }
            default -> false;
        };
    }
}
