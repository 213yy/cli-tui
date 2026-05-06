package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 开关组件 - 布尔值切换
 */
public class ToggleComponent extends BaseComponent {

    private boolean checked = false;
    private String labelOn = "ON";
    private String labelOff = "OFF";
    private ThemeColors themeColors;
    private String onColor = "";
    private String offColor = "";

    public ToggleComponent() {
        super("Toggle", 6, 1);
    }

    public ToggleComponent setLabel(String on, String off) {
        this.labelOn = on;
        this.labelOff = off;
                markDirty();
        return this;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked; markDirty();}

    public void toggle() {
        checked = !checked;
    }

    /** 设置主题颜色 */
    public ToggleComponent theme(ThemeColors colors) {
        this.themeColors = colors;
        if (colors != null) {
            this.onColor = colors.goodFgAnsi();
            this.offColor = colors.mutedFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        if (checked) {
            output.append(onColor).append("[").append(labelOn).append("]").append(RESET);
        } else {
            output.append(offColor).append("[").append(labelOff).append("]").append(RESET);
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case ' ', '\n', '\r' -> {
                toggle();
                yield true;
            }
            default -> false;
        };
    }
}
