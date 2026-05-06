package com.cli.example.feature;

import com.cli.tui.component.Menu;
import com.cli.tui.component.MenuBar;
import com.cli.tui.component.MenuItem;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 菜单系统功能示例
 * 演示 MenuBar / Menu / MenuItem 的完整级联交互
 */
public class MenuFeature extends FeatureAdapter {

    private final MenuBar menuBar;
    private String feedback = "";

    public MenuFeature() {
        super("Menu", "菜单系统 - MenuBar/Menu/MenuItem");

        this.menuBar = new MenuBar(80);

        // ===== File 菜单 =====
        Menu fileMenu = new Menu("File", 28);

        // New 子菜单
        Menu newSubMenu = new Menu("New", 22);
        newSubMenu.addItem(new MenuItem("Project", () -> setFeedback("新建项目")));
        newSubMenu.addItem(new MenuItem("File", () -> setFeedback("新建文件")));
        newSubMenu.addItem(new MenuItem("Folder", () -> setFeedback("新建文件夹")));

        MenuItem newItem = new MenuItem("New");
        newItem.setSubMenu(newSubMenu);
        fileMenu.addItem(newItem);

        fileMenu.addItem(new MenuItem("Open", () -> setFeedback("打开文件")));
        fileMenu.addItem(new MenuItem("Save", "Ctrl+S", () -> setFeedback("保存")));
        fileMenu.addItem(new MenuItem("Save As...", () -> setFeedback("另存为")));
        fileMenu.addSeparator();
        fileMenu.addItem(new MenuItem("Exit", () -> setFeedback("退出应用")));

        // ===== Edit 菜单 =====
        Menu editMenu = new Menu("Edit", 28);
        editMenu.addItem(new MenuItem("Undo", () -> setFeedback("撤销操作")));
        editMenu.addItem(new MenuItem("Redo", () -> setFeedback("重做操作")));
        editMenu.addSeparator();
        editMenu.addItem(new MenuItem("Cut", () -> setFeedback("剪切")));
        editMenu.addItem(new MenuItem("Copy", "Ctrl+C", () -> setFeedback("复制")));
        editMenu.addItem(new MenuItem("Paste", "Ctrl+V", () -> setFeedback("粘贴")));
        editMenu.addSeparator();
        editMenu.addItem(new MenuItem("Preferences", () -> setFeedback("打开首选项")));

        // ===== View 菜单 =====
        Menu viewMenu = new Menu("View", 28);
        final MenuItem[] toolbarRef = new MenuItem[1];
        final MenuItem[] statusRef = new MenuItem[1];
        toolbarRef[0] = new MenuItem("Toolbar", () -> toggleFeedback("Toolbar", toolbarRef[0]));
        toolbarRef[0].setChecked(true);
        statusRef[0] = new MenuItem("Status Bar", () -> toggleFeedback("Status Bar", statusRef[0]));
        statusRef[0].setChecked(true);
        viewMenu.addItem(toolbarRef[0]);
        viewMenu.addItem(statusRef[0]);
        viewMenu.addSeparator();
        viewMenu.addItem(new MenuItem("Zoom In", () -> setFeedback("放大视图")));
        viewMenu.addItem(new MenuItem("Zoom Out", () -> setFeedback("缩小视图")));

        // ===== Help 菜单 =====
        Menu helpMenu = new Menu("Help", 28);
        helpMenu.addItem(new MenuItem("Documentation", () -> setFeedback("打开文档")));
        helpMenu.addItem(new MenuItem("About", () -> setFeedback("关于本应用")));

        // 组装到 MenuBar
        menuBar.addMenu(fileMenu);
        menuBar.addMenu(editMenu);
        menuBar.addMenu(viewMenu);
        menuBar.addMenu(helpMenu);
    }

    private void setFeedback(String msg) {
        this.feedback = msg;
    }

    private void toggleFeedback(String name, MenuItem item) {
        item.setChecked(!item.isChecked());
        this.feedback = (item.isChecked() ? "显示 " : "隐藏 ") + name;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        menuBar.setTheme(colors);
        menuBar.resize(width, menuBar.getHeight());

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("Menu 菜单系统组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 菜单栏（包含可能展开的下拉菜单）
        sb.append(menuBar.render()).append("\n\n");

        // 操作反馈区
        if (!feedback.isEmpty()) {
            sb.append(colors.goodFgAnsi()).append("[操作] ").append(AnsiEscapes.RESET);
            sb.append(colors.fgAnsi()).append(feedback).append(AnsiEscapes.RESET).append("\n\n");
        }

        // 键盘提示
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("←→ 顶层导航  ↓ 展开  Enter 执行  ESC 关闭  字母键 快捷键", width));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        menuBar.handleKey(key);
    }

    @Override
    public boolean isInteracting() {
        return menuBar.getExpandedMenu() != null;
    }

    @Override
    public void reset() {
        menuBar.closeAll();
        feedback = "";
    }

    @Override
    public String getKeyHint() {
        return "←→ 导航  ↓ 展开  Enter 执行  ESC 关闭";
    }
}
