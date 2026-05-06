package com.cli.example.feature;

import com.cli.tui.component.ContextMenu;
import com.cli.tui.component.Menu;
import com.cli.tui.component.ToolBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

/**
 * ToolBar 工具栏与上下文菜单功能示例
 * 演示水平工具栏按钮组、下拉菜单和右键上下文菜单
 */
public class ToolBarFeature extends FeatureAdapter {

    private ToolBar toolBar;
    private ContextMenu contextMenu;
    private boolean contextMenuVisible = false;

    public ToolBarFeature() {
        super("ToolBar", "工具栏 - 图标按钮组与上下文菜单");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        if (toolBar == null) {
            initComponents();
        }

        toolBar.theme(colors);
        toolBar.resize(width, 1);
        toolBar.setPosition(1, 3);

        contextMenu.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("ToolBar 工具栏与 ContextMenu 上下文菜单演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 工具栏渲染
        sb.append(toolBar.render()).append("\n\n");

        // 上下文菜单弹出效果
        if (contextMenuVisible) {
            contextMenu.show(width / 2 - 8, 8);
            sb.append(contextMenu.render()).append("\n");
        }

        // 操作提示
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("[←/→] 切换按钮  [Enter] 执行  [Shift+F10] 上下文菜单  [ESC] 关闭", width));
        sb.append(AnsiEscapes.RESET).append("\n");

        return sb.toString();
    }

    /** 初始化工具栏和上下文菜单组件 */
    private void initComponents() {
        // 工具栏：New, Open, Save（下拉：Save As, Save All）, |, Run, Stop, |, Help
        toolBar = new ToolBar();
        toolBar.addButton("New", () -> {});
        toolBar.addButton("Open", () -> {});

        Menu saveMenu = new Menu();
        saveMenu.addItem("Save As", () -> {});
        saveMenu.addItem("Save All", () -> {});
        toolBar.addDropdown("Save", saveMenu);

        toolBar.addSeparator();
        toolBar.addButton("Run", () -> {});
        toolBar.addButton("Stop", () -> {});
        toolBar.addSeparator();
        toolBar.addButton("Help", () -> {});

        // 上下文菜单：Cut, Copy, Paste, ─, Properties
        Menu ctxMenu = new Menu();
        ctxMenu.addItem("Cut", () -> {});
        ctxMenu.addItem("Copy", () -> {});
        ctxMenu.addItem("Paste", () -> {});
        ctxMenu.addSeparator();
        ctxMenu.addItem("Properties", () -> {});

        contextMenu = new ContextMenu();
        contextMenu.setMenu(ctxMenu);
    }

    @Override
    public void handleKey(int key) {
        // ESC 优先关闭上下文菜单或下拉菜单
        if (key == 27) {
            if (contextMenuVisible) {
                contextMenuVisible = false;
                contextMenu.hide();
                return;
            }
        }

        // Shift+F10 触发上下文菜单
        if (key == KeyResolver.KEY_SHIFT_F10) {
            contextMenuVisible = !contextMenuVisible;
            if (!contextMenuVisible) {
                contextMenu.hide();
            }
            return;
        }

        // 上下文菜单可见时优先委托
        if (contextMenuVisible) {
            boolean handled = contextMenu.handleKey(key);
            if (handled && !contextMenu.isVisible()) {
                contextMenuVisible = false;
            }
            if (handled) return;
        }

        // 委托给工具栏
        if (toolBar != null) {
            toolBar.handleKey(key);
        }
    }

    @Override
    public boolean isInteracting() {
        return contextMenuVisible || (toolBar != null && toolBar.isDropdownExpanded());
    }

    @Override
    public void reset() {
        contextMenuVisible = false;
        if (contextMenu != null) {
            contextMenu.hide();
        }
        if (toolBar != null) {
            toolBar.setFocused(true);
            toolBar.handleKey(27); // 强制关闭 dropdown
        }
    }
}
