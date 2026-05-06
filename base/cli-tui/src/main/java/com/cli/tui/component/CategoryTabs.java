package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.event.SelectionChangedEvent;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 水平分类标签栏组件
 * 左右键切换分类，选中高亮
 */
public class CategoryTabs extends BaseComponent {

    private final List<Tab> tabs = new ArrayList<>();
    private int selectedIndex = 0;
    private ThemeColors themeColors;

    public CategoryTabs(int width) {
        super("CategoryTabs", width, 1);
    }

    public CategoryTabs addTab(String label, int count) {
        tabs.add(new Tab(label, count));
        return this;
    }

    public CategoryTabs theme(ThemeColors colors) {
        this.themeColors = colors;
        return this;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < tabs.size()) {
            selectedIndex = index;
            markDirty();
        }
    }

    public int tabCount() {
        return tabs.size();
    }

    public String getSelectedLabel() {
        return selectedIndex < tabs.size() ? tabs.get(selectedIndex).label : "";
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String activeBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(255, 140, 66);
        String activeFg = themeColors != null ? themeColors.highlightFgAnsi() : AnsiEscapes.fg256(0, 0, 0);
        String normalFg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String mutedFg = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int innerW = width - 2;
        String hStr = String.valueOf(borderChars.horizontal());

        output.append(borderColor).append(borderChars.topLeft()).append(hStr.repeat(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 标签行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);

        // 计算所有标签文本
        StringBuilder tabLine = new StringBuilder();
        for (int i = 0; i < tabs.size(); i++) {
            Tab tab = tabs.get(i);
            if (i > 0) tabLine.append("  ");
            if (i == selectedIndex) {
                tabLine.append("[").append(tab.label).append("(").append(tab.count).append(")]");
            } else {
                tabLine.append(tab.label).append("(").append(tab.count).append(")");
            }
        }

        String tabStr = tabLine.toString();
        int tabW = AnsiUtils.displayWidth(tabStr);
        int pad = Math.max(0, innerW - tabW);
        int leftPad = pad / 2;

        output.append(" ".repeat(leftPad));

        // 逐段渲染标签（带颜色）
        int pos = 0;
        for (int i = 0; i < tabs.size(); i++) {
            if (i > 0) {
                output.append("  ");
                pos += 2;
            }
            Tab tab = tabs.get(i);
            String text;
            if (i == selectedIndex) {
                text = "[" + tab.label + "(" + tab.count + ")]";
            } else {
                text = tab.label + "(" + tab.count + ")";
            }
            int textW = AnsiUtils.displayWidth(text);
            if (i == selectedIndex) {
                output.append(activeBg).append(activeFg).append(AnsiEscapes.BOLD).append(text).append(AnsiEscapes.RESET);
            } else {
                output.append(normalFg).append(text).append(AnsiEscapes.RESET);
            }
            pos += textW;
        }

        int rightPad = Math.max(0, innerW - leftPad - tabW);
        output.append(" ".repeat(rightPad));

        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        output.append(borderColor).append(borderChars.bottomLeft()).append(hStr.repeat(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                if (selectedIndex > 0) {
                    int oldIndex = selectedIndex;
                    selectedIndex--;
                    markDirty();
                    fireEvent(new SelectionChangedEvent(name, oldIndex, selectedIndex, getSelectedLabel()));
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                if (selectedIndex < tabs.size() - 1) {
                    int oldIndex = selectedIndex;
                    selectedIndex++;
                    markDirty();
                    fireEvent(new SelectionChangedEvent(name, oldIndex, selectedIndex, getSelectedLabel()));
                }
                yield true;
            }
            default -> false;
        };
    }

    private static class Tab {
        final String label;
        final int count;
        Tab(String label, int count) {
            this.label = label;
            this.count = count;
        }
    }
}
