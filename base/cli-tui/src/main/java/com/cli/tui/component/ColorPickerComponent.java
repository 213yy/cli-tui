package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 颜色选择器组件
 */
public class ColorPickerComponent extends BaseComponent {

    private int selectedColorIndex = 0;
    private String[] colors = {"Red", "Green", "Blue", "Yellow", "Purple", "Cyan", "Orange", "Pink"};
    private ThemeColors themeColors;

    public ColorPickerComponent() {
        super("ColorPicker", 60, 4);
    }

    public ColorPickerComponent setColors(String[] colors) {
        this.colors = colors;
        return this;
    }

    public ColorPickerComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        int innerW = width - 2;

        // 构建颜色文本
        StringBuilder colorText = new StringBuilder();
        colorText.append("Color: ");
        for (int i = 0; i < colors.length; i++) {
            if (i == selectedColorIndex) {
                colorText.append("[").append(colors[i]).append("]").append(" ");
            } else {
                colorText.append(colors[i]).append("  ");
            }
        }
        String ct = colorText.toString();
        int ctW = ct.length();
        int availW = innerW - 2; // 左右各1空格
        int pad = Math.max(0, availW - ctW);

        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        if (ctW > availW) {
            output.append(ct.substring(0, availW));
        } else {
            output.append(ct);
        }
        output.append(" ".repeat(pad + 1));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                selectedColorIndex = Math.max(0, selectedColorIndex - 1);
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                selectedColorIndex = Math.min(colors.length - 1, selectedColorIndex + 1);
                yield true;
            }
            default -> false;
        };
    }
}
