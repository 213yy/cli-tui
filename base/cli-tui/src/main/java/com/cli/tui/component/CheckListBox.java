package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 复选列表框组件 - 每行带复选框的多选列表（类似 Windows CheckedListBox）
 */
public class CheckListBox extends BaseComponent {

    /** 复选项数据 */
    private final List<CheckItem> items = new ArrayList<>();
    /** 当前选中索引 */
    private int selectedIndex = 0;
    /** 滚动偏移量 */
    private int scrollOffset = 0;

    /**
     * 复选项内部类
     */
    public static class CheckItem {
        private final String label;
        private boolean checked;

        public CheckItem(String label, boolean checked) {
            this.label = label;
            this.checked = checked;
        }

        public String getLabel() {
            return label;
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean checked) {
            this.checked = checked;
        }
    }

    public CheckListBox(int width, int height) {
        super("CheckListBox", width, height);
    }

    /** 添加未勾选项 */
    public CheckListBox addItem(String label) {
        items.add(new CheckItem(label, false));
                markDirty();
        return this;
    }

    /** 添加指定勾选状态的项 */
    public CheckListBox addItem(String label, boolean checked) {
        items.add(new CheckItem(label, checked));
                markDirty();
        return this;
    }

    /** 切换指定项的勾选状态 */
    public void toggleChecked(int index) {
        if (index >= 0 && index < items.size()) {
            CheckItem item = items.get(index);
            item.setChecked(!item.isChecked());
        }
    }

    /** 返回所有已勾选项的索引 */
    public List<Integer> getCheckedIndices() {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isChecked()) {
                result.add(i);
            }
        }
        return result;
    }

    /** 返回所有已勾选项的标签 */
    public List<String> getCheckedLabels() {
        List<String> result = new ArrayList<>();
        for (CheckItem item : items) {
            if (item.isChecked()) {
                result.add(item.getLabel());
            }
        }
        return result;
    }

    /** 设置当前选中索引 */
    public void setSelectedIndex(int index) {
        if (index >= 0 && index < items.size()) {
            selectedIndex = index;
            adjustScroll();
        markDirty();

        }
    }

    /** 获取当前选中索引 */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /** 获取当前选中项的标签 */
    public String getSelectedLabel() {
        if (selectedIndex >= 0 && selectedIndex < items.size()) {
            return items.get(selectedIndex).getLabel();
        }
        return null;
    }

    /** 向上移动选择 */
    public void moveUp() {
        if (selectedIndex > 0) {
            selectedIndex--;
            adjustScroll();
        }
    }

    /** 向下移动选择 */
    public void moveDown() {
        if (selectedIndex < items.size() - 1) {
            selectedIndex++;
            adjustScroll();
        }
    }

    /** 获取所有复选项 */
    public List<CheckItem> getItems() {
        return new ArrayList<>(items);
    }

    /** 重置所有勾选状态和选中索引 */
    public void clearSelection() {
        selectedIndex = 0;
        scrollOffset = 0;
        for (CheckItem item : items) {
            item.setChecked(false);
        }
    }

    /** 获取可见行数（不含边框） */
    private int getVisibleCount() {
        return Math.max(1, height - 2);
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderC = themeColors != null ? themeColors.borderFgAnsi() : "";
        String accentC = themeColors != null ? themeColors.accentFgAnsi() : "";
        String mutedC = themeColors != null ? themeColors.mutedFgAnsi() : "";
        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : "";
        String highlightFg = themeColors != null ? themeColors.highlightFgAnsi() : "";

        int innerW = Math.max(1, width - 2);
        int visibleCount = getVisibleCount();

        // 顶边框
        output.append(borderC)
            .append(borderChars.topLeft())
            .append(borderChars.hLine(innerW))
            .append(borderChars.topRight())
            .append(RESET)
            .append("\n");

        if (items.isEmpty()) {
            // 无数据时填充空白行
            for (int i = 0; i < visibleCount; i++) {
                output.append(borderC).append(borderChars.vertical()).append(RESET);
                output.append(" ".repeat(innerW));
                output.append(borderC).append(borderChars.vertical()).append(RESET).append("\n");
            }
        } else {
            int end = Math.min(scrollOffset + visibleCount, items.size());

            // 渲染数据行
            for (int i = scrollOffset; i < end; i++) {
                output.append(borderC).append(borderChars.vertical()).append(RESET);

                CheckItem item = items.get(i);
                boolean isSelected = (i == selectedIndex);
                String label = item.getLabel();

                // 复选框占 4 列: "[x] " 或 "[ ] "，左侧留 1 空格边距
                int labelMaxWidth = Math.max(0, innerW - 5);
                int labelDisplayWidth = AnsiUtils.displayWidth(label);
                if (labelDisplayWidth > labelMaxWidth) {
                    label = AnsiUtils.truncateToWidth(label, labelMaxWidth - 3) + "...";
                    labelDisplayWidth = AnsiUtils.displayWidth(label);
                }

                int padLen = Math.max(0, innerW - 5 - labelDisplayWidth);

                if (isSelected) {
                    // 选中行：高亮背景 + 高亮前景
                    output.append(highlightBg).append(highlightFg).append(" ");
                    if (item.isChecked()) {
                        output.append("[")
                            .append(accentC).append("x")
                            .append(highlightBg).append(highlightFg).append("] ");
                    } else {
                        output.append(mutedC).append("[ ] ")
                            .append(RESET).append(highlightBg).append(highlightFg);
                    }
                    output.append(label);
                    if (padLen > 0) {
                        output.append(" ".repeat(padLen));
                    }
                    output.append(RESET);
                } else {
                    // 未选中行
                    output.append(" ");
                    if (item.isChecked()) {
                        output.append("[")
                            .append(accentC).append("x")
                            .append(RESET).append("] ");
                    } else {
                        output.append(mutedC).append("[ ] ").append(RESET);
                    }
                    output.append(label);
                    if (padLen > 0) {
                        output.append(" ".repeat(padLen));
                    }
                }

                output.append(borderC).append(borderChars.vertical()).append(RESET).append("\n");
            }

            // 填充剩余空白行
            int renderedCount = end - scrollOffset;
            for (int i = renderedCount; i < visibleCount; i++) {
                output.append(borderC).append(borderChars.vertical()).append(RESET);
                output.append(" ".repeat(innerW));
                output.append(borderC).append(borderChars.vertical()).append(RESET).append("\n");
            }
        }

        // 底边框
        output.append(borderC)
            .append(borderChars.bottomLeft())
            .append(borderChars.hLine(innerW))
            .append(borderChars.bottomRight())
            .append(RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (items.isEmpty()) {
            return false;
        }

        return switch (key) {
            case 'k', 'K', com.cli.tui.input.KeyResolver.KEY_UP -> {
                moveUp();
                yield true;
            }
            case 'j', 'J', com.cli.tui.input.KeyResolver.KEY_DOWN -> {
                moveDown();
                yield true;
            }
            case ' ' -> {
                toggleChecked(selectedIndex);
                yield true;
            }
            default -> false;
        };
    }

    /** 调整滚动偏移，确保选中项在可视区域内 */
    private void adjustScroll() {
        int visibleCount = getVisibleCount();
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        } else if (selectedIndex >= scrollOffset + visibleCount) {
            scrollOffset = selectedIndex - visibleCount + 1;
        }
    }
}
