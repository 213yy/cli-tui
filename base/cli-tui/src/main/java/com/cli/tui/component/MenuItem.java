package com.cli.tui.component;

/**
 * 菜单项数据类 - 可以是普通项、分隔线、勾选项或子菜单
 * 纯数据类，不继承 BaseComponent，无 render/handleKey 逻辑
 */
public class MenuItem {

    private final String label;
    private String shortcut;
    private Runnable action;
    private boolean checked;
    private Menu subMenu;
    private boolean enabled = true;

    /**
     * 创建普通菜单项或分隔线（label 为 "-" 时视为分隔线）
     */
    public MenuItem(String label) {
        this.label = label;
    }

    /**
     * 创建带点击动作的菜单项
     */
    public MenuItem(String label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    /**
     * 创建带快捷键和点击动作的菜单项
     */
    public MenuItem(String label, String shortcut, Runnable action) {
        this.label = label;
        this.shortcut = shortcut;
        this.action = action;
    }

    // ========== getter ==========

    public String getLabel() {
        return label;
    }

    public String getShortcut() {
        return shortcut;
    }

    public Runnable getAction() {
        return action;
    }

    public boolean isChecked() {
        return checked;
    }

    public Menu getSubMenu() {
        return subMenu;
    }

    public boolean isEnabled() {
        return enabled;
    }

    // ========== setter ==========

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setSubMenu(Menu subMenu) {
        this.subMenu = subMenu;
    }

    /**
     * 判断是否为分隔线
     */
    public boolean isSeparator() {
        return "-".equals(label);
    }
}
