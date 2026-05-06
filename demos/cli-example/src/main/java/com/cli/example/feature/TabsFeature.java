package com.cli.example.feature;

import com.cli.tui.component.TextComponent;
import com.cli.tui.component.TabsComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 标签页功能 - 组合 TabsComponent 组件
 */
public class TabsFeature extends FeatureAdapter {

    private final TabsComponent tabs;

    public TabsFeature() {
        super("Tabs", "标签页 - 多面板切换");

        // 创建标签页组件
        this.tabs = new TabsComponent(60, 15);
        tabs.addTab("Overview", new TextComponent("这是概览页面，显示系统整体状态和关键指标。\n\n• 服务器运行中\n• 内存使用率: 67%\n• CPU 使用率: 45%\n• 磁盘空间: 234GB"));
        tabs.addTab("Settings", new TextComponent("系统设置面板，配置各种选项。\n\n[ ] 启用自动更新\n[x] 启用调试模式\n[x] 允许远程访问\n[ ] 禁用匿名访问"));
        tabs.addTab("Users", new TextComponent("用户管理界面。\n\nadmin      - 管理员 - Active\njohn_doe   - 用户   - Active\ntest_user  - 测试   - Inactive\nguest      - 访客   - Blocked"));
        tabs.addTab("Logs", new TextComponent("系统日志记录。\n\n12:30:15 [INFO] Server started\n12:30:20 [INFO] User login: admin\n12:35:42 [WARN] High memory usage\n12:40:00 [ERROR] Connection timeout"));
        tabs.addTab("Help", new TextComponent("帮助文档和指南。\n\n快捷键说明:\n\nj/k - 上/下移动\nEnter - 确认选择\nESC - 返回/关闭\nT - 切换主题"));

        this.component = tabs;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题
        tabs.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TabsComponent 标签页组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 标签页内容
        sb.append(tabs.render());

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append("\n");
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 切换标签  [1-5] 直接跳转", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        // 委托给 TabsComponent 处理
        tabs.handleKey(key);
    }

    @Override
    public void reset() {
        tabs.setSelectedIndex(0);
    }
}