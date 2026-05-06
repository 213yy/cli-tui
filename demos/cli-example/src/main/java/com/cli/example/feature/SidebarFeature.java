package com.cli.example.feature;

import com.cli.tui.component.SidebarComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 侧边栏功能 - 两种模式：短列表（无滚动条）和长列表（带滚动条）
 */
public class SidebarFeature extends FeatureAdapter {

    private final SidebarComponent shortSidebar;
    private final SidebarComponent longSidebar;
    private int selectedSidebar = 0; // 0=短列表, 1=长列表

    public SidebarFeature() {
        super("Sidebar", "侧边栏 - 导航菜单");

        // 短列表：数据不超过一屏，无需滚动条
        this.shortSidebar = new SidebarComponent(24, 8);
        shortSidebar.addItem("Dashboard", "▸");
        shortSidebar.addItem("Analytics", "●");
        shortSidebar.addItem("Files", "◆");
        shortSidebar.addItem("Users", "►");
        shortSidebar.addItem("Settings", "■");
        shortSidebar.addItem("Help", "▸");

        // 长列表：数据超过一屏，带滚动条
        this.longSidebar = new SidebarComponent(24, 10);
        longSidebar.addItem("Dashboard", "▸");
        longSidebar.addItem("Analytics", "●");
        longSidebar.addItem("Files", "◆");
        longSidebar.addItem("Users", "►");
        longSidebar.addItem("Settings", "■");
        longSidebar.addItem("Messages", "▸");
        longSidebar.addItem("Notifications", "●");
        longSidebar.addItem("Calendar", "◆");
        longSidebar.addItem("Tasks", "►");
        longSidebar.addItem("Reports", "■");
        longSidebar.addItem("Database", "▸");
        longSidebar.addItem("Security", "●");
        longSidebar.addItem("Network", "◆");
        longSidebar.addItem("Logging", "►");
        longSidebar.addItem("Backup", "■");
        longSidebar.addItem("Deploy", "▸");
        longSidebar.addItem("Monitoring", "●");
        longSidebar.addItem("Plugins", "◆");
        longSidebar.addItem("API", "►");
        longSidebar.addItem("Cache", "■");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        shortSidebar.theme(colors);
        longSidebar.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("SidebarComponent 侧边栏组件演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        // 渲染当前选中的侧边栏
        // 预留：标题1行 + tab1行 + 提示1行 + 空行2个 = 5行
        int availableH = Math.max(6, height - 5);
        int sidebarW = Math.min(30, width);
        SidebarComponent active = selectedSidebar == 0 ? shortSidebar : longSidebar;
        active.resize(sidebarW, Math.min(availableH, active.getHeight()));

        // Tab 标签行（左对齐在组件正上方）
        String tab1Text = selectedSidebar == 0 ? "[ 短列表 ]" : "短列表";
        String tab2Text = selectedSidebar == 1 ? "[ 长列表(滚动) ]" : "长列表(滚动)";
        String tabLine = tab1Text + "   " + tab2Text;
        sb.append(colors.accentFgAnsi()).append(tabLine).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        sb.append(active.render()).append("\n");

        // 快捷键提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[Tab] 切换模式  [↑/↓] 移动选择  [PgUp/PgDn] 翻页", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == '\t') {
            selectedSidebar = (selectedSidebar + 1) % 2;
            return;
        }
        SidebarComponent active = selectedSidebar == 0 ? shortSidebar : longSidebar;
        active.handleKey(key);
    }

    @Override
    public void reset() {
        selectedSidebar = 0;
    }
}
