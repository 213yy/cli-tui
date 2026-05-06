package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 侧边栏组件 - 支持滚动条和分页
 */
public class SidebarComponent extends BaseComponent {

    private final List<Item> items = new ArrayList<>();
    private int selectedIndex = 0;
    private int scrollOffset = 0;
    private Consumer<Integer> onSelect = null;
    private ThemeColors themeColors;

    public SidebarComponent(int width, int height) {
        super("Sidebar", width, height);
    }

    public SidebarComponent addItem(String label) {
        items.add(new Item(label, null));
                markDirty();
        return this;
    }

    public SidebarComponent addItem(String label, String icon) {
        items.add(new Item(label, icon));
                markDirty();
        return this;
    }

    public SidebarComponent onSelect(Consumer<Integer> callback) {
        this.onSelect = callback;
        return this;
    }

    public SidebarComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    /** 可见行数（去掉上下边框） */
    private int visibleCount() {
        return height - 2;
    }

    /** 调整 scrollOffset 确保选中项可见 */
    private void adjustScroll() {
        int vc = visibleCount();
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        } else if (selectedIndex >= scrollOffset + vc) {
            scrollOffset = selectedIndex - vc + 1;
        }
        // 边界保护
        int maxOffset = Math.max(0, items.size() - vc);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));
    }

    /** 计算滚动条位置 (0 到 visibleCount-1)，-1 表示不需要滚动条 */
    private int getScrollBarPosition() {
        int vc = visibleCount();
        if (items.size() <= vc) return -1;
        int totalScrollable = items.size() - vc;
        if (totalScrollable <= 0) return -1;
        int scrollPos = (scrollOffset * (vc - 1)) / totalScrollable;
        return Math.min(scrollPos, vc - 1);
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String selectedBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(255, 140, 66);
        String selectedFg = themeColors != null ? themeColors.highlightFgAnsi() : AnsiEscapes.fg256(0, 0, 0);
        String normalColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        int vc = visibleCount();
        int innerW = width - 2;
        boolean needScrollbar = items.size() > vc;
        int contentW = needScrollbar ? innerW - 1 : innerW;

        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        int scrollBarPos = getScrollBarPosition();

        for (int i = 0; i < vc; i++) {
            int itemIdx = i + scrollOffset;
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);

            if (itemIdx < items.size()) {
                Item item = items.get(itemIdx);
                boolean isSelected = (itemIdx == selectedIndex);

                String iconStr = item.icon != null ? item.icon + " " : "";
                int iconW = item.icon != null ? AnsiUtils.displayWidth(item.icon + " ") : 0;
                int labelW = AnsiUtils.displayWidth(item.label);
                int pad = Math.max(0, contentW - 1 - iconW - labelW);

                if (isSelected) {
                    output.append(selectedBg).append(selectedFg);
                    output.append(" ").append(iconStr).append(item.label);
                    output.append(" ".repeat(pad));
                    output.append(AnsiEscapes.RESET);
                } else {
                    output.append(" ").append(mutedColor).append(iconStr).append(AnsiEscapes.RESET).append(normalColor).append(item.label);
                    output.append(" ".repeat(pad));
                    output.append(AnsiEscapes.RESET);
                }
            } else {
                output.append(" ".repeat(contentW));
            }

            // 滚动条列
            if (needScrollbar) {
                if (i == scrollBarPos) {
                    output.append(borderColor).append("█").append(AnsiEscapes.RESET);
                } else {
                    output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
                }
            } else {
                // 不需要滚动条时补空格（保持宽度一致）
            }

            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // 底部边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (items.isEmpty()) return false;

        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                    adjustScroll();
                    if (onSelect != null) onSelect.accept(selectedIndex);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                if (selectedIndex < items.size() - 1) {
                    selectedIndex++;
                    adjustScroll();
                    if (onSelect != null) onSelect.accept(selectedIndex);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_UP -> {
                int vc = visibleCount();
                selectedIndex = Math.max(0, selectedIndex - vc);
                markDirty();
                adjustScroll();
                if (onSelect != null) onSelect.accept(selectedIndex);
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_DOWN -> {
                int vc = visibleCount();
                selectedIndex = Math.min(items.size() - 1, selectedIndex + vc);
                markDirty();
                adjustScroll();
                if (onSelect != null) onSelect.accept(selectedIndex);
                yield true;
            }
            default -> false;
        };
    }

    private static class Item {
        String label;
        String icon;
        Item(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }
}
