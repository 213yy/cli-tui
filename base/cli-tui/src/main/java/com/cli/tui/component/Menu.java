package com.cli.tui.component;

import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 下拉菜单组件 - 支持级联子菜单
 * 继承 BaseComponent，带边框绘制和键盘导航
 */
public class Menu extends BaseComponent {

    private final String title;
    private final List<MenuItem> items = new ArrayList<>();
    private int selectedIndex = 0;
    private Menu parentMenu;
    private Menu expandedSubMenu;
    private boolean open = true;

    public Menu(String title, int width) {
        super("Menu", width, 0);
        this.title = title;
        updateHeight();
    }

    /** 便利构造：无标题，默认宽度 20 */
    public Menu() {
        super("Menu", 20, 0);
        this.title = "";
        updateHeight();
    }

    // ========== 数据操作 ==========

    public void addItem(MenuItem item) {
        items.add(item);
        updateHeight();
        markDirty();

    }

    /** 便利方法：添加带动作的菜单项 */
    public void addItem(String label, Runnable action) {
        items.add(new MenuItem(label, action));
        updateHeight();
        markDirty();

    }

    /** 便利方法：添加带快捷键的菜单项 */
    public void addItem(String label, String shortcut, Runnable action) {
        items.add(new MenuItem(label, shortcut, action));
        updateHeight();
        markDirty();

    }

    public void addSeparator() {
        items.add(new MenuItem("-"));
        updateHeight();
        markDirty();

    }

    public String getTitle() {
        return title;
    }

    public List<MenuItem> getItems() {
        return new ArrayList<>(items);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < items.size()) {
            selectedIndex = index; markDirty();}
    }

    public MenuItem getSelectedItem() {
        if (selectedIndex >= 0 && selectedIndex < items.size()) {
            return items.get(selectedIndex);
        }
        return null;
    }

    public void setParentMenu(Menu parentMenu) {
        this.parentMenu = parentMenu;
    }

    public Menu getParentMenu() {
        return parentMenu;
    }

    public Menu getExpandedSubMenu() {
        return expandedSubMenu;
    }

    // ========== 状态管理 ==========

    public boolean isOpen() {
        return open;
    }

    public void open() {
        this.open = true;
        updateHeight();
    }

    public void close() {
        this.open = false;
        if (expandedSubMenu != null) {
            expandedSubMenu.close();
            expandedSubMenu = null;
        }
        selectedIndex = 0;
        updateHeight();
    }

    /**
     * 关闭当前菜单及所有父级菜单
     */
    public void closeAll() {
        close();
        if (parentMenu != null) {
            parentMenu.closeAll();
        }
    }

    // ========== 兼容旧 API（ContextMenu / ToolBar 使用）==========

    /** 兼容旧 API：显示菜单 */
    public void show() {
        open();
    }

    /** 兼容旧 API：隐藏菜单 */
    public void hide() {
        close();
    }

    /** 兼容旧 API：判断是否可见 */
    public boolean isVisible() {
        return isOpen();
    }

    /** 兼容旧 API：设置主题 */
    public void theme(ThemeColors colors) {
        setTheme(colors);
        markDirty();

    }

    // ========== 渲染 ==========

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderC = themeColors != null ? themeColors.borderFgAnsi() : "";
        String fgC = themeColors != null ? themeColors.fgAnsi() : "";
        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : "";
        String highlightFg = themeColors != null ? themeColors.highlightFgAnsi() : "";
        String mutedC = themeColors != null ? themeColors.mutedFgAnsi() : "";

        int innerW = Math.max(1, width - 2);

        // 顶部边框
        output.append(borderC)
            .append(borderChars.topLeft())
            .append(borderChars.hLine(innerW))
            .append(borderChars.topRight())
            .append(RESET)
            .append("\n");

        // 菜单项逐行渲染
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            boolean isSelected = (i == selectedIndex);

            output.append(borderC).append(borderChars.vertical()).append(RESET);

            if (item.isSeparator()) {
                // 分隔线：tRight + hLine(innerW-2) + tLeft，总宽度 = innerW
                output.append(borderC)
                    .append(borderChars.tRight())
                    .append(borderChars.hLine(Math.max(0, innerW - 2)))
                    .append(borderChars.tLeft())
                    .append(RESET);
            } else {
                String label = item.getLabel();
                String shortcut = item.getShortcut();
                boolean hasSubMenu = item.getSubMenu() != null;

                // 勾选标记
                String checkMark = item.isChecked() ? "✓ " : "  ";
                String leftPad = " ";

                // 标签截断处理
                int labelMaxW = innerW - 6;
                int labelDw = AnsiUtils.displayWidth(label);
                if (labelDw > labelMaxW) {
                    label = AnsiUtils.truncateToWidth(label, labelMaxW - 3) + "...";
                    labelDw = AnsiUtils.displayWidth(label);
                }

                // 右侧内容：子菜单箭头 或 快捷键
                String rightContent = "";
                if (hasSubMenu) {
                    rightContent = "▶";
                } else if (shortcut != null && !shortcut.isEmpty()) {
                    rightContent = shortcut;
                }
                int rightDw = AnsiUtils.displayWidth(rightContent);

                // 计算中间填充空格数，使内容精确填满 innerW
                int fixedLeft = AnsiUtils.displayWidth(leftPad) + AnsiUtils.displayWidth(checkMark) + labelDw;
                int midPad = Math.max(0, innerW - fixedLeft - rightDw - 1);
                String content = leftPad + checkMark + label + " ".repeat(midPad) + rightContent + " ";

                int contentDw = AnsiUtils.displayWidth(content);
                if (contentDw > innerW) {
                    content = AnsiUtils.truncateToWidth(content, innerW);
                } else if (contentDw < innerW) {
                    content = content + " ".repeat(innerW - contentDw);
                }

                // 根据状态应用样式
                if (isSelected && item.isEnabled()) {
                    output.append(highlightBg).append(highlightFg)
                        .append(content)
                        .append(RESET);
                } else if (!item.isEnabled()) {
                    output.append(mutedC)
                        .append(content)
                        .append(RESET);
                } else {
                    output.append(fgC).append(content).append(RESET);
                }
            }

            output.append(borderC).append(borderChars.vertical()).append(RESET).append("\n");
        }

        // 底部边框
        output.append(borderC)
            .append(borderChars.bottomLeft())
            .append(borderChars.hLine(innerW))
            .append(borderChars.bottomRight())
            .append(RESET);

        // 级联子菜单追加在下方
        if (expandedSubMenu != null) {
            output.append("\n").append(expandedSubMenu.render());
        }

        return output.toString();
    }

    // ========== 键盘事件 ==========

    @Override
    public boolean handleKey(int key) {
        // 优先将事件交给展开的子菜单
        if (expandedSubMenu != null) {
            boolean handled = expandedSubMenu.handleKey(key);
            if (expandedSubMenu == null || !expandedSubMenu.isOpen()) {
                expandedSubMenu = null;
            }
            updateHeight();
            if (handled) {
                return true;
            }
        }

        return switch (key) {
            case 'k', 'K', KeyResolver.KEY_UP -> {
                moveSelection(-1);
                yield true;
            }
            case 'j', 'J', KeyResolver.KEY_DOWN -> {
                moveSelection(1);
                yield true;
            }
            case KeyResolver.KEY_RIGHT -> {
                MenuItem item = getSelectedItem();
                if (item != null && item.getSubMenu() != null) {
                    expandedSubMenu = item.getSubMenu();
                    expandedSubMenu.setParentMenu(this);
                    expandedSubMenu.open();
                    expandedSubMenu.setFocused(true);
                    updateHeight();
                    yield true;
                }
                yield false;
            }
            case KeyResolver.KEY_LEFT -> {
                if (expandedSubMenu != null) {
                    expandedSubMenu.close();
                    expandedSubMenu = null;
                    updateHeight();
                    yield true;
                } else if (parentMenu != null) {
                    parentMenu.collapseSubMenu();
                    yield true;
                }
                yield false;
            }
            case '\n', '\r', ' ' -> {
                MenuItem item = getSelectedItem();
                if (item != null && item.isEnabled() && !item.isSeparator()) {
                    if (item.getAction() != null) {
                        item.getAction().run();
                    }
                    if (item.getSubMenu() != null) {
                        expandedSubMenu = item.getSubMenu();
                        expandedSubMenu.setParentMenu(this);
                        expandedSubMenu.open();
                        expandedSubMenu.setFocused(true);
                        updateHeight();
                    }
                }
                yield true;
            }
            case 27 -> {
                close();
                yield true;
            }
            default -> false;
        };
    }

    // ========== 内部辅助方法 ==========

    /** 根据内容更新高度 */
    private void updateHeight() {
        this.height = items.size() + 2; // 上下边框 + 每项1行
        if (expandedSubMenu != null && expandedSubMenu.isOpen()) {
            this.height += expandedSubMenu.getHeight();
        }
    }

    @Override
    public void setTheme(ThemeColors colors) {
        super.setTheme(colors);
        for (MenuItem item : items) {
            if (item.getSubMenu() != null) {
                item.getSubMenu().setTheme(colors);
            }
        }
        if (expandedSubMenu != null) {
            expandedSubMenu.setTheme(colors);
        }
    }

    /** 移动选择项，跳过分隔线 */
    private void moveSelection(int delta) {
        if (items.isEmpty()) return;
        int start = selectedIndex;
        do {
            selectedIndex += delta;
            if (selectedIndex < 0) selectedIndex = items.size() - 1;
            if (selectedIndex >= items.size()) selectedIndex = 0;
            if (selectedIndex == start) break;
        } while (items.get(selectedIndex).isSeparator());
    }

    /** 折叠当前展开的子菜单 */
    public void collapseSubMenu() {
        if (expandedSubMenu != null) {
            expandedSubMenu.close();
            expandedSubMenu = null;
            updateHeight();
        }
    }
}
