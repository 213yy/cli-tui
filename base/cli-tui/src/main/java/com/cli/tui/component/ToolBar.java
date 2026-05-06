package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 工具栏组件 - 水平排列的图标/文字按钮组
 */
public class ToolBar extends BaseComponent {

    /**
     * 工具项类型
     */
    public enum ToolItemType {
        /** 普通按钮 */
        BUTTON,
        /** 分隔线 */
        SEPARATOR,
        /** 下拉按钮（内嵌 Menu） */
        DROPDOWN
    }

    /**
     * 工具项
     */
    public static class ToolItem {
        public final ToolItemType type;
        public final String label;
        public final Runnable action;
        public final Menu menu;

        public ToolItem(ToolItemType type, String label, Runnable action, Menu menu) {
            this.type = type;
            this.label = label;
            this.action = action;
            this.menu = menu;
        }
    }

    private final List<ToolItem> items = new ArrayList<>();
    private int selectedIndex = 0;
    private boolean dropdownExpanded = false;

    public ToolBar() {
        super("ToolBar", 80, 1);
    }

    /**
     * 添加普通按钮
     */
    public ToolBar addButton(String label, Runnable action) {
        items.add(new ToolItem(ToolItemType.BUTTON, label, action, null));
                markDirty();
        return this;
    }

    /**
     * 添加分隔线
     */
    public ToolBar addSeparator() {
        items.add(new ToolItem(ToolItemType.SEPARATOR, null, null, null));
                markDirty();
        return this;
    }

    /**
     * 添加下拉按钮
     */
    public ToolBar addDropdown(String label, Menu menu) {
        items.add(new ToolItem(ToolItemType.DROPDOWN, label, null, menu));
                markDirty();
        return this;
    }

    public List<ToolItem> getItems() {
        return items;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public boolean isDropdownExpanded() {
        return dropdownExpanded;
    }

    public void theme(ThemeColors colors) {
        this.themeColors = colors;
        for (ToolItem item : items) {
            if (item.menu != null) {
                item.menu.theme(colors);
                item.menu.setBorderStyle(borderStyle);
        markDirty();

            }
        }
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.BG_BLUE;
        String highlightFg = themeColors != null ? themeColors.highlightFgAnsi() : AnsiEscapes.WHITE;
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        // 构建单行工具栏
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            ToolItem item = items.get(i);
            if (item.type == ToolItemType.SEPARATOR) {
                line.append("  ").append(mutedColor).append("|").append(AnsiEscapes.RESET).append("  ");
            } else {
                boolean isSelected = (i == selectedIndex);
                String display = "[" + item.label + (item.type == ToolItemType.DROPDOWN ? " ▼" : "") + "]";
                if (isSelected) {
                    line.append(highlightBg).append(highlightFg)
                        .append(" ").append(display).append(" ")
                        .append(AnsiEscapes.RESET);
                } else {
                    line.append(" ").append(display).append(" ");
                }
                line.append("  ");
            }
        }

        output.append(line.toString().stripTrailing());

        // 下拉菜单展开时，在下方渲染菜单（空格缩进，相对定位）
        if (dropdownExpanded) {
            ToolItem selectedItem = items.get(selectedIndex);
            if (selectedItem.type == ToolItemType.DROPDOWN && selectedItem.menu != null) {
                // 计算菜单位置（相对于工具栏左侧的偏移）
                int menuX = 0;
                for (int i = 0; i < selectedIndex; i++) {
                    ToolItem item = items.get(i);
                    if (item.type == ToolItemType.SEPARATOR) {
                        menuX += 7;
                    } else {
                        String display = "[" + item.label + (item.type == ToolItemType.DROPDOWN ? " ▼" : "") + "]";
                        menuX += display.length() + 4;
                    }
                }
                menuX += 2;

                String menuRender = selectedItem.menu.render();
                String[] menuLines = menuRender.split("\n");
                for (String menuLine : menuLines) {
                    output.append("\n");
                    output.append(" ".repeat(menuX));
                    output.append(menuLine);
                }
            }
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        // 下拉菜单展开时优先委托给菜单
        if (dropdownExpanded) {
            ToolItem selectedItem = items.get(selectedIndex);
            if (selectedItem.type == ToolItemType.DROPDOWN && selectedItem.menu != null) {
                boolean handled = selectedItem.menu.handleKey(key);
                if (handled && !selectedItem.menu.isVisible()) {
                    dropdownExpanded = false;
                }
                if (handled) return true;
            }
            if (key == 27) {
                dropdownExpanded = false;
                if (selectedItem.menu != null) {
                    selectedItem.menu.hide();
                    selectedItem.menu.setFocused(false);
                }
                return true;
            }
        }

        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                    skipSeparators(-1);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT -> {
                if (selectedIndex < items.size() - 1) {
                    selectedIndex++;
                    skipSeparators(1);
                }
                yield true;
            }
            case '\n', '\r', ' ' -> {
                ToolItem item = items.get(selectedIndex);
                if (item.type == ToolItemType.BUTTON && item.action != null) {
                    item.action.run();
                } else if (item.type == ToolItemType.DROPDOWN && item.menu != null) {
                    dropdownExpanded = true;
                    item.menu.show();
                    item.menu.setFocused(true);
                }
                yield true;
            }
            case 27 -> {
                if (dropdownExpanded) {
                    dropdownExpanded = false;
                    ToolItem item = items.get(selectedIndex);
                    if (item.menu != null) {
                        item.menu.hide();
                        item.menu.setFocused(false);
                    }
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    /** 跳过分隔线 */
    private void skipSeparators(int delta) {
        while (selectedIndex >= 0 && selectedIndex < items.size()
               && items.get(selectedIndex).type == ToolItemType.SEPARATOR) {
            selectedIndex += delta;
        }
        if (selectedIndex < 0) selectedIndex = 0;
        if (selectedIndex >= items.size()) selectedIndex = items.size() - 1;
    }
}
