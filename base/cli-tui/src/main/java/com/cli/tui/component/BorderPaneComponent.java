package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 边框布局组件（ASCII 边框，无特殊字符）
 */
@Deprecated
public class BorderPaneComponent extends BaseComponent {

    private String northText = "North";
    private String southText = "South";
    private String westText = "West";
    private String eastText = "East";
    private String centerText = "Center";
    private ThemeColors themeColors;

    public BorderPaneComponent() {
        super("BorderPane", 50, 10);
    }

    public BorderPaneComponent setNorthText(String text) {
        this.northText = text;
        return this;
    }

    public BorderPaneComponent setSouthText(String text) {
        this.southText = text;
        return this;
    }

    public BorderPaneComponent setWestText(String text) {
        this.westText = text;
        return this;
    }

    public BorderPaneComponent setEastText(String text) {
        this.eastText = text;
        return this;
    }

    public BorderPaneComponent setCenterText(String text) {
        this.centerText = text;
                markDirty();
        return this;
    }

    public BorderPaneComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String fgColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);

        int innerWidth = width - 2;
        int centerWidth = innerWidth - 12;

        // 顶边框（ASCII）
        output.append("+").append("-".repeat(innerWidth)).append("+").append("\n");

        // North (顶部)
        output.append("|").append(centerText(northText, innerWidth)).append("|").append("\n");

        // 分隔线
        output.append("+").append("-".repeat(5)).append("+").append("-".repeat(centerWidth)).append("+").append("-".repeat(5)).append("+").append("\n");

        // West | Center | East 行
        int centerHeight = height - 4;
        for (int i = 0; i < centerHeight; i++) {
            String centerContent = i == centerHeight / 2 ? centerText : (i == centerHeight / 2 - 1 ? "-".repeat(10) : " ");
            output.append("|").append(mutedColor).append(centerText(westText, 5)).append(AnsiEscapes.RESET);
            output.append("|").append(fgColor).append(centerText(centerContent, centerWidth)).append(AnsiEscapes.RESET);
            output.append("|").append(mutedColor).append(centerText(eastText, 5)).append(AnsiEscapes.RESET).append("|").append("\n");
        }

        // 分隔线
        output.append("+").append("-".repeat(5)).append("+").append("-".repeat(centerWidth)).append("+").append("-".repeat(5)).append("+").append("\n");

        // South (底部)
        output.append("|").append(centerText(southText, innerWidth)).append("|").append("\n");

        // 底边框
        output.append("+").append("-".repeat(innerWidth)).append("+");

        return output.toString();
    }

    private String centerText(String text, int width) {
        if (text == null || text.isEmpty()) {
            return " ".repeat(width);
        }
        int displayWidth = com.cli.tui.core.AnsiUtils.displayWidth(text);
        if (displayWidth >= width) {
            return com.cli.tui.core.AnsiUtils.truncateToWidth(text, width - 1) + " ";
        }
        int padding = (width - displayWidth) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - padding - displayWidth);
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
