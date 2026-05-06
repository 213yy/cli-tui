package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.core.CharsetManager;
import com.cli.tui.theme.ThemeColors;

/**
 * 颜色块组件 - 显示色值预览
 */
public class ColorBlockComponent extends BaseComponent {

    private String label = "";
    private int r = 255, g = 140, b = 66;
    private ThemeColors themeColors;

    public ColorBlockComponent() {
        super("ColorBlock", 30, 5);
    }

    public ColorBlockComponent setLabel(String label) {
        this.label = label != null ? label : "";
                markDirty();
        return this;
    }

    public ColorBlockComponent setColor(int r, int g, int b) {
        this.r = Math.max(0, Math.min(255, r));
        this.g = Math.max(0, Math.min(255, g));
        this.b = Math.max(0, Math.min(255, b));
        return this;
    }

    public ColorBlockComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        CharsetManager cm = CharsetManager.getInstance();
        String borderC = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String fgC = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.WHITE;
        String mutedC = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int innerW = width - 2;
        int blockSize = Math.min(innerW - 4, 16);

        // 顶边框
        output.append(borderC).append(cm.tl());
        output.append(cm.hl().repeat(innerW));
        output.append(cm.tr()).append(AnsiEscapes.RESET).append("\n");

        // 标签行
        output.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET);
        output.append(" ").append(fgC).append(centerText(label, innerW - 2)).append(AnsiEscapes.RESET);
        output.append(" ").append(borderC).append(cm.vl()).append(AnsiEscapes.RESET).append("\n");

        // 颜色块（使用背景色填充）
        String bgColor = AnsiEscapes.bg256(r, g, b);
        String fgColor = AnsiEscapes.fg256(255 - r, 255 - g, 255 - b);  // 反色前景
        int blockW = blockSize;
        int padLeft = (innerW - blockW) / 2;

        output.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET);
        output.append(" ".repeat(padLeft));
        output.append(bgColor).append(fgColor).append(cm.hl().repeat(blockW)).append(AnsiEscapes.RESET);
        output.append(" ".repeat(innerW - padLeft - blockW));
        output.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET).append("\n");

        // RGB 值行
        output.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET);
        String rgbStr = String.format("RGB(%d,%d,%d)", r, g, b);
        int rgbPad = (innerW - rgbStr.length()) / 2;
        output.append(" ".repeat(rgbPad));
        output.append(mutedC).append(rgbStr).append(AnsiEscapes.RESET);
        output.append(" ".repeat(innerW - rgbPad - rgbStr.length()));
        output.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET).append("\n");

        // 底部边框
        output.append(borderC).append(cm.bl());
        output.append(cm.hl().repeat(innerW));
        output.append(cm.br()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    private String centerText(String text, int width) {
        if (text == null) text = "";
        int len = AnsiUtils.visibleLength(text);
        if (len >= width) return text.substring(0, Math.max(0, width - 1)) + " ";
        int pad = width - len;
        return " ".repeat(pad / 2) + text + " ".repeat(pad - pad / 2);
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}