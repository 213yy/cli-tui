package com.cli.tui.component;

import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

/**
 * 菜单按钮组件 - 点击后弹出 Menu
 * 继承 BaseComponent，支持展开/收起状态切换
 */
@Deprecated
public class MenuButton extends BaseComponent {

    private String label;
    private Menu menu;
    private boolean expanded;

    public MenuButton(String label, int width) {
        super("MenuButton", width, 1);
        this.label = label;
    }

    public void setLabel(String label) {
        this.label = label; markDirty();}

    public String getLabel() {
        return label;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public Menu getMenu() {
        return menu;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
        updateHeight();
        markDirty();

    }

    // ========== 渲染 ==========

    @Override
    protected String doRender() {
        output.setLength(0);

        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : "";
        String highlightFg = themeColors != null ? themeColors.highlightFgBoldAnsi() : "";
        String fgC = themeColors != null ? themeColors.fgAnsi() : "";

        String display = "[ " + label + " ▼ ]";

        if (focused || expanded) {
            output.append(highlightBg).append(highlightFg)
                .append(display)
                .append(RESET);
        } else {
            output.append(fgC).append(display).append(RESET);
        }

        // 展开状态下追加菜单内容
        if (expanded && menu != null) {
            output.append("\n").append(menu.render());
        }

        return output.toString();
    }

    // ========== 键盘事件 ==========

    @Override
    public boolean handleKey(int key) {
        // 若菜单已展开，优先交给菜单处理
        if (expanded && menu != null) {
            boolean handled = menu.handleKey(key);
            if (!menu.isOpen()) {
                expanded = false;
            }
            updateHeight();
            if (handled) {
                return true;
            }
        }

        return switch (key) {
            case ' ', '\n', '\r' -> {
                if (menu != null) {
                    expanded = !expanded;
                    if (expanded) {
                        menu.open();
                        menu.setFocused(true);
                    } else {
                        menu.close();
                    }
                    updateHeight();
                }
                yield true;
            }
            case 27 -> { // ESC 收起菜单
                if (expanded) {
                    expanded = false;
                    if (menu != null) {
                        menu.close();
                    }
                    updateHeight();
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    // ========== 内部辅助 ==========

    private void updateHeight() {
        this.height = 1; // 按钮本身占1行
        if (expanded && menu != null) {
            this.height += menu.getHeight();
        }
    }

    @Override
    public void setTheme(ThemeColors colors) {
        super.setTheme(colors);
        if (menu != null) {
            menu.setTheme(colors);
        }
    }
}
