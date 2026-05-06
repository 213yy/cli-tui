package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.event.ActionEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 列表框组件
 */
public class ListBox extends BaseComponent {

    private List<String> items = new ArrayList<>();
    private int selectedIndex = 0;
    private int visibleCount = 10;
    private int scrollOffset = 0;
    private Consumer<Integer> onSelect = null;

    public ListBox(int visibleCount) {
        super("ListBox", 30, visibleCount + 2);
        this.visibleCount = visibleCount;
    }

    public ListBox addItem(String item) {
        items.add(item);
                markDirty();
        return this;
    }

    public ListBox setItems(List<String> items) {
        this.items.clear();
        this.items.addAll(items);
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

        }
    }

    public String getSelected() {
        if (selectedIndex >= 0 && selectedIndex < items.size()) {
            return items.get(selectedIndex);
        }
        return null;
    }

    public ListBox onSelect(Consumer<Integer> callback) {
        this.onSelect = callback;
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderC = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String scrollBarColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        int innerW = width - 2;
        int contentW = Math.max(1, innerW - 1); // 留出滚动条位置（滚动条仅占1列）
        int scrollBarW = 1;

        // 是否有滚动条
        boolean hasScrollBar = items.size() > visibleCount;
        int scrollBarPos = hasScrollBar ? getScrollBarPosition() : -1;

        // 顶边框
        output.append(borderC).append(borderChars.topLeft());
        if (contentW > 0) output.append(borderChars.hLine(contentW));
        if (hasScrollBar) output.append(borderChars.hLine(scrollBarW));
        output.append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 列表项
        int end = Math.min(scrollOffset + visibleCount, items.size());
        int renderedCount = end - scrollOffset;

        // 渲染数据项
        for (int i = scrollOffset; i < end; i++) {
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);

            boolean isSelected = (i == selectedIndex);
            String item = items.get(i);

            // 截断过长项（使用displayWidth处理CJK字符）
            int maxItemLen = contentW - 2;
            int itemDisplayWidth = AnsiUtils.displayWidth(item);
            if (itemDisplayWidth > maxItemLen) {
                item = AnsiUtils.truncateToWidth(item, maxItemLen - 3) + "...";
            }

            if (isSelected) {
                output.append(AnsiEscapes.BOLD);
                output.append(AnsiEscapes.bg256(0, 80, 120));
                output.append(">");
                output.append(" ").append(item);
                int padLen = maxItemLen - AnsiUtils.displayWidth(item);
                if (padLen > 0) output.append(" ".repeat(padLen));
                output.append(AnsiEscapes.RESET);
            } else {
                output.append("  ").append(item);
                int padLen = maxItemLen - AnsiUtils.displayWidth(item);
                if (padLen > 0) output.append(" ".repeat(padLen));
            }

            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);

            // 滚动条
            if (hasScrollBar) {
                int visualIdx = i - scrollOffset;
                if (visualIdx == scrollBarPos) {
                    output.append(scrollBarColor).append("█").append(AnsiEscapes.RESET);
                } else {
                    output.append(scrollBarColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
                }
            }

            output.append("\n");
        }

        // 填充空白行（确保边框对齐）
        for (int i = renderedCount; i < visibleCount; i++) {
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(" ".repeat(contentW));
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            if (hasScrollBar) {
                output.append(scrollBarColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            }
            output.append("\n");
        }

        // 底边框
        output.append(borderC).append(borderChars.bottomLeft());
        if (contentW > 0) output.append(borderChars.hLine(contentW));
        if (hasScrollBar) output.append(borderChars.hLine(scrollBarW));
        output.append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    /** 计算滚动条位置 (0 到 visibleCount-1) */
    private int getScrollBarPosition() {
        if (items.size() <= visibleCount) return -1;
        int totalScrollable = items.size() - visibleCount;
        int scrollPos = (scrollOffset * (visibleCount - 1)) / totalScrollable;
        return Math.min(scrollPos, visibleCount - 1);
    }

    @Override
    public boolean handleKey(int key) {
        if (items.isEmpty()) return false;

        return switch (key) {
            case 'k', 'K', com.cli.tui.input.KeyResolver.KEY_UP -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                    adjustScroll();
                }
                yield true;
            }
            case 'j', 'J', com.cli.tui.input.KeyResolver.KEY_DOWN -> {
                if (selectedIndex < items.size() - 1) {
                    selectedIndex++;
                    adjustScroll();
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_UP -> {
                selectedIndex = Math.max(0, selectedIndex - visibleCount);
                markDirty();
                adjustScroll();
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_DOWN -> {
                selectedIndex = Math.min(items.size() - 1, selectedIndex + visibleCount);
                markDirty();
                adjustScroll();
                yield true;
            }
            case 'g' -> { selectedIndex = 0; adjustScroll(); yield true; }
            case 'G' -> { selectedIndex = items.size() - 1; adjustScroll(); yield true; }
            case '\n', '\r' -> {
                if (onSelect != null) {
                    onSelect.accept(selectedIndex);
                }
                fireEvent(new ActionEvent(name, "select", getSelected()));
                yield true;
            }
            default -> false;
        };
    }

    private void adjustScroll() {
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        } else if (selectedIndex >= scrollOffset + visibleCount) {
            scrollOffset = selectedIndex - visibleCount + 1;
        }
    }
}
