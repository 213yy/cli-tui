package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;

import java.util.ArrayList;
import java.util.List;

/**
 * 单选框组件
 */
@Deprecated
public class RadioBox extends BaseComponent {

    private String label;
    private List<String> options = new ArrayList<>();
    private int selectedIndex = 0;

    public RadioBox(String label, List<String> options) {
        super("RadioBox", 40, options.size() + 1);
        this.label = label;
        this.options.addAll(options);
    }

    public RadioBox addOption(String option) {
        options.add(option);
                markDirty();
        return this;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < options.size()) {
            selectedIndex = index; markDirty();}
    }

    public String getSelected() {
        if (selectedIndex >= 0 && selectedIndex < options.size()) {
            return options.get(selectedIndex);
        }
        return null;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        output.append(label);
        output.append("\n");

        for (int i = 0; i < options.size(); i++) {
            boolean isSelected = (i == selectedIndex);
            boolean isFocusedRow = focused && (i == selectedIndex);

            if (isSelected) {
                output.append(AnsiEscapes.BOLD);
                output.append(focused ? AnsiEscapes.cursorRight(1) : "");
                output.append("(●) ");
                output.append(options.get(i));
                output.append(AnsiEscapes.RESET);
            } else {
                output.append("( ) ");
                output.append(options.get(i));
            }
            output.append("\n");
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (!focused) return false;

        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN -> {
                if (selectedIndex < options.size() - 1) {
                    selectedIndex++;
                }
                yield true;
            }
            case ' ', '\n', '\r' -> {
                // 确认选择
                yield true;
            }
            default -> false;
        };
    }
}
