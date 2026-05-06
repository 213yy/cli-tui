package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;

/**
 * 复选框组件
 */
@Deprecated
public class CheckBox extends BaseComponent {

    private String label;
    private boolean checked = false;
    private Runnable onToggle = null;

    public CheckBox(String label) {
        super("CheckBox", 40, 1);
        this.label = label;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked; markDirty();}

    public void toggle() {
        this.checked = !this.checked;
        if (onToggle != null) {
            onToggle.run();
        }
    }

    public CheckBox setOnToggle(Runnable callback) {
        this.onToggle = callback;
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String checkMark = checked ? "█" : " ";
        String checkStr = checked ? AnsiEscapes.BOLD + AnsiEscapes.GREEN + "[■] " + AnsiEscapes.RESET
                                       : "[ ] ";

        if (focused) {
            output.append(AnsiEscapes.BOLD);
        }
        output.append(checkStr);
        output.append(label);
        if (focused) {
            output.append(AnsiEscapes.RESET);
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (!focused) return false;

        return switch (key) {
            case ' ', '\n', '\r' -> {
                toggle();
                yield true;
            }
            default -> false;
        };
    }
}
