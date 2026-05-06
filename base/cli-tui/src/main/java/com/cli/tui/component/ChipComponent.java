package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 芯片/标签组组件
 */
public class ChipComponent extends BaseComponent {

    private final java.util.List<String> chips = new java.util.ArrayList<>();
    private final java.util.List<Boolean> selected = new java.util.ArrayList<>();
    private int focusedIndex = 0;
    private ThemeColors themeColors;

    public ChipComponent() {
        super("Chip", 0, 1);
    }

    public ChipComponent addChip(String label) {
        chips.add(label);
        selected.add(false);
                markDirty();
        return this;
    }

    public ChipComponent setChips(java.util.List<String> chips) {
        this.chips.clear();
        this.selected.clear();
        for (String chip : chips) {
            this.chips.add(chip);
            this.selected.add(false);
        }
        return this;
    }

    public ChipComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String activeBg = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String activeFg = themeColors != null ? themeColors.highlightFgAnsi() : AnsiEscapes.fg256(0, 0, 0);
        String inactiveColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        for (int i = 0; i < chips.size(); i++) {
            if (i > 0) output.append(" ");
            if (selected.get(i)) {
                output.append(activeBg).append(activeFg).append("[").append(chips.get(i)).append("]").append(AnsiEscapes.RESET);
            } else if (i == focusedIndex) {
                output.append(inactiveColor).append("<").append(chips.get(i)).append(">").append(AnsiEscapes.RESET);
            } else {
                output.append(inactiveColor).append("[").append(chips.get(i)).append("]").append(AnsiEscapes.RESET);
            }
        }
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                focusedIndex = Math.max(0, focusedIndex - 1);
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                focusedIndex = Math.min(chips.size() - 1, focusedIndex + 1);
                yield true;
            }
            case ' ', '\n', '\r' -> {
                if (focusedIndex >= 0 && focusedIndex < selected.size()) {
                    selected.set(focusedIndex, !selected.get(focusedIndex));
                }
                yield true;
            }
            default -> false;
        };
    }
}