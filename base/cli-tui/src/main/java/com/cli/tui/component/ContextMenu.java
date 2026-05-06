package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 上下文菜单组件 - 复用 Menu 的内部逻辑
 */
public class ContextMenu extends BaseComponent {

    private Menu menu;
    private int triggerKey;
    private boolean visible = false;

    public ContextMenu() {
        super("ContextMenu", 20, 5);
        this.triggerKey = 0;
    }

    /**
     * 设置内部菜单
     */
    public void setMenu(Menu menu) {
        this.menu = menu;
        if (menu != null) {
            this.width = menu.getWidth();
            this.height = menu.getHeight();
        }
    }

    public Menu getMenu() {
        return menu;
    }

    /**
     * 设置触发键
     */
    public void setTriggerKey(int key) {
        this.triggerKey = key; markDirty();}

    public int getTriggerKey() {
        return triggerKey;
    }

    /**
     * 在指定坐标显示上下文菜单（1-based 坐标）
     */
    public void show(int x, int y) {
        this.x = x;
        this.y = y;
        this.visible = true;
        if (menu != null) {
            menu.setPosition(x, y);
            menu.show();
        }
    }

    /**
     * 隐藏上下文菜单
     */
    public void hide() {
        this.visible = false;
        if (menu != null) {
            menu.hide();
        }
    }

    public boolean isVisible() {
        return visible;
    }

    public void theme(ThemeColors colors) {
        this.themeColors = colors;
        if (menu != null) {
            menu.theme(colors);
        markDirty();

        }
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        if (!visible || menu == null) {
            return "";
        }

        String menuRender = menu.render();
        if (menuRender.isEmpty()) {
            return "";
        }

        // 每行以 AnsiEscapes.moveTo(x, y) 开头，确保菜单位置正确
        String[] lines = menuRender.split("\n");
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                output.append("\n");
            }
            output.append(AnsiEscapes.moveTo(this.x, this.y + i));
            output.append(lines[i]);
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (triggerKey != 0 && key == triggerKey) {
            if (visible) {
                hide();
            } else {
                show(this.x, this.y);
            }
            return true;
        }

        if (key == 27) { // ESC
            if (visible) {
                hide();
                return true;
            }
        }

        if (visible && menu != null) {
            boolean handled = menu.handleKey(key);
            if (handled && !menu.isVisible()) {
                hide();
            }
            return handled;
        }

        return false;
    }
}
