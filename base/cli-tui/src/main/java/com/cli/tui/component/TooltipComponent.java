package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 工具提示组件
 */
public class TooltipComponent extends BaseComponent {

    private String text = "";
    private ThemeColors themeColors;

    public TooltipComponent(String text) {
        super("Tooltip", AnsiUtils.displayWidth(text) + 4, 3);
        this.text = text;
    }

    public TooltipComponent setText(String text) {
        this.text = text;
                markDirty();
        return this;
    }

    public TooltipComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String textColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);

        int innerW = width - 2;
        int textW = AnsiUtils.displayWidth(text);
        int pad = Math.max(0, innerW - textW - 2); // 左右各1空格
        int leftPad = pad / 2;
        int rightPad = pad - leftPad;

        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ".repeat(leftPad + 1));
        output.append(textColor).append(AnsiUtils.truncateToWidth(text, innerW - 2)).append(AnsiEscapes.RESET);
        output.append(" ".repeat(rightPad + 1));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
