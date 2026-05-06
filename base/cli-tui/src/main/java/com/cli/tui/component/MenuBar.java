package com.cli.tui.component;

import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 顶部水平菜单栏组件
 * 单行水平排列，支持展开下拉菜单和键盘导航
 */
public class MenuBar extends BaseComponent {

    private final List<Menu> menus = new ArrayList<>();
    private int selectedIndex = 0;
    private Menu expandedMenu;

    public MenuBar(int width) {
        super("MenuBar", width, 1);
    }

    public void addMenu(Menu menu) {
        menus.add(menu); markDirty();}

    public List<Menu> getMenus() {
        return new ArrayList<>(menus);
    }

    public Menu getExpandedMenu() {
        return expandedMenu;
    }

    /**
     * 关闭所有展开的菜单
     */
    public void closeAll() {
        if (expandedMenu != null) {
            expandedMenu.closeAll();
            expandedMenu = null;
        }
        for (Menu menu : menus) {
            menu.close();
        }
        updateHeight();
    }

    // ========== 渲染 ==========

    @Override
    protected String doRender() {
        output.setLength(0);

        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : "";
        String highlightFg = themeColors != null ? themeColors.highlightFgBoldAnsi() : "";
        String fgC = themeColors != null ? themeColors.fgAnsi() : "";

        // 菜单栏单行： [ File ]  [ Edit ]  [ View ]
        StringBuilder barSb = new StringBuilder();
        for (int i = 0; i < menus.size(); i++) {
            Menu menu = menus.get(i);
            String label = menu.getTitle();
            boolean isSelected = (i == selectedIndex);
            boolean isExpanded = (menu == expandedMenu);

            String display = " " + label + " ";
            if (isExpanded || isSelected) {
                barSb.append(highlightBg).append(highlightFg)
                    .append(display)
                    .append(RESET);
            } else {
                barSb.append(fgC).append(display).append(RESET);
            }

            // 菜单间保留两个空格间距
            if (i < menus.size() - 1) {
                barSb.append("  ");
            }
        }

        output.append(barSb.toString());

        // 下方追加展开的菜单内容
        if (expandedMenu != null) {
            output.append("\n").append(expandedMenu.render());
        }

        return output.toString();
    }

    // ========== 键盘事件 ==========

    @Override
    public boolean handleKey(int key) {
        // 优先交给展开的菜单处理
        if (expandedMenu != null) {
            boolean handled = expandedMenu.handleKey(key);
            // 如果菜单已关闭，同步清除引用
            if (!expandedMenu.isOpen()) {
                expandedMenu = null;
            }
            updateHeight();
            if (handled) {
                return true;
            }
        }

        return switch (key) {
            case 'h', 'H', KeyResolver.KEY_LEFT -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                    if (expandedMenu != null) {
                        expandedMenu.close();
                        expandedMenu = menus.get(selectedIndex);
                        expandedMenu.open();
                        expandedMenu.setFocused(true);
                    }
                }
                yield true;
            }
            case 'l', 'L', KeyResolver.KEY_RIGHT -> {
                if (selectedIndex < menus.size() - 1) {
                    selectedIndex++;
                    if (expandedMenu != null) {
                        expandedMenu.close();
                        expandedMenu = menus.get(selectedIndex);
                        expandedMenu.open();
                        expandedMenu.setFocused(true);
                    }
                }
                yield true;
            }
            case 'j', 'J', KeyResolver.KEY_DOWN -> {
                if (expandedMenu == null && !menus.isEmpty()) {
                    expandedMenu = menus.get(selectedIndex);
                    expandedMenu.open();
                    expandedMenu.setFocused(true);
                    updateHeight();
                }
                yield true;
            }
            case 27 -> { // ESC 关闭展开的菜单
                if (expandedMenu != null) {
                    expandedMenu.closeAll();
                    expandedMenu = null;
                    updateHeight();
                }
                yield true;
            }
            default -> {
                // 字母快捷键直接打开对应菜单（通过 label 首字母匹配）
                // 注：终端环境下 Alt+字母 难以统一捕获，故采用直接字母匹配
                if (key >= 'A' && key <= 'Z' || key >= 'a' && key <= 'z') {
                    char ch = Character.toLowerCase((char) key);
                    for (int i = 0; i < menus.size(); i++) {
                        String title = menus.get(i).getTitle();
                        if (!title.isEmpty() && Character.toLowerCase(title.charAt(0)) == ch) {
                            selectedIndex = i;
                            markDirty();
                            if (expandedMenu != null) {
                                expandedMenu.close();
                            }
                            expandedMenu = menus.get(i);
                            expandedMenu.open();
                            expandedMenu.setFocused(true);
                            updateHeight();
                            yield true;
                        }
                    }
                }
                yield false;
            }
        };
    }

    // ========== 内部辅助 ==========

    private void updateHeight() {
        this.height = 1; // 菜单栏本身占1行
        if (expandedMenu != null) {
            this.height += expandedMenu.getHeight();
        }
    }

    @Override
    public void setTheme(ThemeColors colors) {
        super.setTheme(colors);
        for (Menu menu : menus) {
            menu.setTheme(colors);
        }
    }
}
