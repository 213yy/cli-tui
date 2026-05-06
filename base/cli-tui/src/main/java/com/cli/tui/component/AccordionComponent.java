package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 手风琴/折叠面板组件
 */
public class AccordionComponent extends BaseComponent {

    private final List<Panel> panels = new ArrayList<>();
    private int selectedIndex = 0;
    private ThemeColors themeColors;

    public AccordionComponent() {
        super("Accordion", 50, 10);
    }

    public AccordionComponent addPanel(String title, String content) {
        panels.add(new Panel(title, content));
        markDirty();
        return this;
    }

    public AccordionComponent theme(ThemeColors colors) {
        this.themeColors = colors;
        markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String contentColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int idx = 0;
        for (Panel panel : panels) {
            boolean isSelected = (idx == selectedIndex);
            boolean isExpanded = isSelected;

            String prefix = isExpanded ? "▼ " : "▶ ";
            int innerW = width - 2;
            output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
            output.append(isSelected ? titleColor : mutedColor).append(prefix).append(panel.title).append(AnsiEscapes.RESET);
            output.append(" ".repeat(Math.max(0, innerW - 1 - AnsiUtils.displayWidth(prefix) - AnsiUtils.displayWidth(panel.title))));
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

            if (isExpanded) {
                output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(AnsiEscapes.RESET).append("\n");
                // 支持多行内容，每行单独包装边框
                String[] lines = panel.content.split("\n", -1);
                for (String line : lines) {
                    int lineW = AnsiUtils.displayWidth(line);
                    int pad = Math.max(0, innerW - 1 - lineW);
                    output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
                    output.append(contentColor).append(line).append(AnsiEscapes.RESET);
                    output.append(" ".repeat(pad));
                    output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
                }
            }

            output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET).append("\n");
            idx++;
        }
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                selectedIndex = Math.max(0, selectedIndex - 1);
                markDirty();
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                selectedIndex = Math.min(panels.size() - 1, selectedIndex + 1);
                markDirty();
                yield true;
            }
            default -> false;
        };
    }

    private static class Panel {
        String title;
        String content;
        Panel(String title, String content) {
            this.title = title;
            this.content = content;
        }
    }
}
