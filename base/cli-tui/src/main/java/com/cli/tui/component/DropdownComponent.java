package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 下拉选择组件
 */
public class DropdownComponent extends BaseComponent {

    private final List<String> items = new ArrayList<>();
    private int selectedIndex = 0;
    private boolean expanded = false;
    private ThemeColors themeColors;

    public DropdownComponent() {
        super("Dropdown", 25, 1);
    }

    public DropdownComponent addItem(String item) {
        items.add(item);
                markDirty();
        return this;
    }

    public DropdownComponent setItems(List<String> items) {
        this.items.clear();
        this.items.addAll(items);
        return this;
    }

    public DropdownComponent select(int index) {
        if (index >= 0 && index < items.size()) {
            this.selectedIndex = index;
        }
        return this;
    }

    public String getSelected() {
        if (selectedIndex >= 0 && selectedIndex < items.size()) {
            return items.get(selectedIndex);
        }
        return "";
    }

    public DropdownComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    private void appendSpaces(int count) {
        for (int i = 0; i < count; i++) {
            output.append(" ");
        }
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String selectedColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int innerW = width - 2;
        String selected = getSelected();
        int selectedW = selected.length();

        // 收起状态：│ selected padding ▼ │ → padding = innerW - selectedW - 3 (空格+▼+空格)
        int collapsedPad = Math.max(0, innerW - selectedW - 3);

        if (!expanded) {
            output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
            output.append(selectedColor).append(selected).append(AnsiEscapes.RESET);
            appendSpaces(collapsedPad);
            output.append(mutedColor).append("▼").append(AnsiEscapes.RESET);
            output.append(" ").append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
            output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        } else {
            output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
            output.append(selectedColor).append(selected).append(AnsiEscapes.RESET);
            appendSpaces(collapsedPad);
            output.append(mutedColor).append("▲").append(AnsiEscapes.RESET);
            output.append(" ").append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
            output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(AnsiEscapes.RESET).append("\n");

            // 展开状态：│ > item padding │ → padding = innerW - itemLen - 4 (空格+>+空格+item+空格)
            for (int i = 0; i < items.size(); i++) {
                String item = items.get(i);
                int itemW = item.length();
                int itemPad = Math.max(0, innerW - itemW - 4);
                output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
                if (i == selectedIndex) {
                    output.append(AnsiEscapes.REVERSE).append(">");
                } else {
                    output.append(" ");
                }
                output.append(" ").append(item);
                appendSpaces(itemPad);
                output.append(" ").append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
            }

            output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case ' ', '\n', '\r' -> {
                expanded = !expanded;
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                if (expanded && selectedIndex > 0) {
                    selectedIndex--;
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                if (expanded && selectedIndex < items.size() - 1) {
                    selectedIndex++;
                }
                yield true;
            }
            case 27 -> {  // ESC
                expanded = false;
                yield true;
            }
            default -> false;
        };
    }
}
