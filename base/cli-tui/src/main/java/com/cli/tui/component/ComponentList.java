package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.event.SelectionChangedEvent;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 组件列表组件
 * 左侧组件名称列表，带选择指示器和滚动条
 */
public class ComponentList extends BaseComponent {

    private final List<String> items = new ArrayList<>();
    private int selectedIndex = 0;
    private int scrollOffset = 0;
    private Consumer<Integer> onSelect;
    private ThemeColors themeColors;

    public ComponentList(int width, int height) {
        super("ComponentList", width, height);
    }

    public ComponentList setItems(List<String> items) {
        this.items.clear();
        this.items.addAll(items);
        this.selectedIndex = 0;
        this.scrollOffset = 0;
        markDirty();
        return this;
    }

    public ComponentList onSelect(Consumer<Integer> callback) {
        this.onSelect = callback;
        return this;
    }

    public ComponentList theme(ThemeColors colors) {
        this.themeColors = colors;
        return this;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < items.size()) {
            selectedIndex = index;
            adjustScroll();
            markDirty();
            if (onSelect != null) onSelect.accept(selectedIndex);
        }
    }

    public String getSelectedItem() {
        return selectedIndex < items.size() ? items.get(selectedIndex) : "";
    }

    /** 可见行数 */
    private int visibleCount() {
        return height - 2; // 上下边框
    }

    /** 调整 scrollOffset 确保选中项可见 */
    private void adjustScroll() {
        int vc = visibleCount();
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        } else if (selectedIndex >= scrollOffset + vc) {
            scrollOffset = selectedIndex - vc + 1;
        }
        int maxOffset = Math.max(0, items.size() - vc);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));
    }

    /** 滚动条位置 */
    private int getScrollBarPosition() {
        int vc = visibleCount();
        if (items.size() <= vc) return -1;
        int totalScrollable = Math.max(1, items.size() - vc);
        return Math.min((scrollOffset * (vc - 1)) / totalScrollable, vc - 1);
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String selectedBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(255, 140, 66);
        String selectedFg = themeColors != null ? themeColors.highlightFgAnsi() : AnsiEscapes.fg256(0, 0, 0);
        String normalFg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String dimBorder = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(100, 100, 100);
        String accentFg = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 184, 77);

        int vc = visibleCount();
        int innerW = width - 2;
        boolean needScrollbar = items.size() > vc;
        int contentW = needScrollbar ? innerW - 1 : innerW;
        String hStr = String.valueOf(borderChars.horizontal());

        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft()).append(hStr.repeat(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        int scrollBarPos = getScrollBarPosition();

        for (int i = 0; i < vc; i++) {
            int itemIdx = i + scrollOffset;
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);

            if (itemIdx < items.size()) {
                boolean isSelected = (itemIdx == selectedIndex);
                String name = items.get(itemIdx);
                int nameW = AnsiUtils.displayWidth(name);
                int pad = Math.max(0, contentW - 2 - nameW);

                if (isSelected) {
                    output.append(selectedBg).append(selectedFg).append(AnsiEscapes.BOLD);
                    output.append(" >").append(name);
                    output.append(" ".repeat(pad));
                    output.append(AnsiEscapes.RESET);
                } else {
                    output.append("  ").append(normalFg).append(name);
                    output.append(" ".repeat(pad));
                    output.append(AnsiEscapes.RESET);
                }
            } else {
                output.append(" ".repeat(contentW));
            }

            // 滚动条
            if (needScrollbar) {
                if (i == scrollBarPos) {
                    output.append(accentFg).append("#").append(AnsiEscapes.RESET);
                } else {
                    output.append(dimBorder).append("|").append(AnsiEscapes.RESET);
                }
            }

            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // 底部边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(hStr.repeat(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    /**
     * 渲染内容行（不含边框），用于嵌入外层框架
     * @param targetWidth 目标宽度（含 padding）
     * @return 内容行数组，每行宽度恰好为 targetWidth
     */
    public String[] renderContentLines(int targetWidth) {
        int vc = visibleCount();
        String[] lines = new String[vc];
        String selectedBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(255, 140, 66);
        String selectedFg = themeColors != null ? themeColors.highlightFgAnsi() : AnsiEscapes.fg256(0, 0, 0);
        String normalFg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String dimBorder = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(100, 100, 100);
        String accentFg = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 184, 77);
        boolean needScrollbar = items.size() > vc;
        int contentW = needScrollbar ? targetWidth - 1 : targetWidth;
        int scrollBarPos = getScrollBarPosition();

        for (int i = 0; i < vc; i++) {
            StringBuilder line = new StringBuilder();
            int itemIdx = i + scrollOffset;
            if (itemIdx < items.size()) {
                boolean isSelected = (itemIdx == selectedIndex);
                String name = items.get(itemIdx);
                int nameW = AnsiUtils.displayWidth(name);
                int pad = Math.max(0, contentW - 2 - nameW);
                if (isSelected) {
                    line.append(selectedBg).append(selectedFg).append(AnsiEscapes.BOLD);
                    line.append(" >").append(name);
                    line.append(" ".repeat(pad));
                    line.append(AnsiEscapes.RESET);
                } else {
                    line.append("  ").append(normalFg).append(name);
                    line.append(" ".repeat(pad));
                    line.append(AnsiEscapes.RESET);
                }
            } else {
                line.append(" ".repeat(contentW));
            }
            if (needScrollbar) {
                if (i == scrollBarPos) {
                    line.append(accentFg).append("#").append(AnsiEscapes.RESET);
                } else {
                    line.append(dimBorder).append("|").append(AnsiEscapes.RESET);
                }
            }
            // 补齐到目标宽度
            int dw = AnsiUtils.displayWidth(line.toString());
            if (dw < targetWidth) line.append(" ".repeat(targetWidth - dw));
            lines[i] = line.toString();
        }
        return lines;
    }

    @Override
    public boolean handleKey(int key) {
        if (items.isEmpty()) return false;

        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                if (selectedIndex > 0) {
                    int oldIndex = selectedIndex;
                    selectedIndex--;
                    adjustScroll();
                    markDirty();
                    if (onSelect != null) onSelect.accept(selectedIndex);
                    fireEvent(new SelectionChangedEvent(name, oldIndex, selectedIndex, getSelectedItem()));
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                if (selectedIndex < items.size() - 1) {
                    int oldIndex = selectedIndex;
                    selectedIndex++;
                    adjustScroll();
                    markDirty();
                    if (onSelect != null) onSelect.accept(selectedIndex);
                    fireEvent(new SelectionChangedEvent(name, oldIndex, selectedIndex, getSelectedItem()));
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_UP -> {
                int vc = visibleCount();
                int oldIndex = selectedIndex;
                selectedIndex = Math.max(0, selectedIndex - vc);
                adjustScroll();
                markDirty();
                if (onSelect != null) onSelect.accept(selectedIndex);
                fireEvent(new SelectionChangedEvent(name, oldIndex, selectedIndex, getSelectedItem()));
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_DOWN -> {
                int vc = visibleCount();
                int oldIndex = selectedIndex;
                selectedIndex = Math.min(items.size() - 1, selectedIndex + vc);
                adjustScroll();
                markDirty();
                if (onSelect != null) onSelect.accept(selectedIndex);
                fireEvent(new SelectionChangedEvent(name, oldIndex, selectedIndex, getSelectedItem()));
                yield true;
            }
            default -> false;
        };
    }
}
