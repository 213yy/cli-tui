package com.cli.example.feature;

import com.cli.tui.component.NavigationView;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 导航视图功能 - NavigationView 组件演示
 */
public class NavigationViewFeature extends FeatureAdapter {

    private final NavigationView navView;

    public NavigationViewFeature() {
        super("NavigationView", "导航视图 - Win11 设置左侧导航风格");
        this.navView = new NavigationView(30, 12);
        navView.addHeader("系统设置")
               .addItem("常规", "⚙")
               .addItem("显示", "🖥")
               .addItem("声音", "🔊")
               .addItem("网络", "🌐")
               .addSeparator()
               .addHeader("个性化")
               .addItem("主题", "🎨")
               .addItem("颜色", "🎨")
               .addItem("字体", "✎")
               .addSeparator()
               .addHeader("账户")
               .addItem("用户信息", "👤")
               .addItem("登录选项", "🔒");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        navView.theme(colors);
        navView.resize(Math.min(30, Math.max(20, width - 4)), Math.min(12, height - 6));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("NavigationView 导航视图演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("↑↓: 导航  Enter: 确认", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(navView.render()).append("\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        navView.handleKey(key);
    }
}
