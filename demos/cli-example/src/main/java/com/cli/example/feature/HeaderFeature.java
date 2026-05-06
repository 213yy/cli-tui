package com.cli.example.feature;

import com.cli.tui.component.TitleBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 页面头部功能 - Header展示
 */
public class HeaderFeature extends FeatureAdapter {

    private final TitleBar titleBar;

    public HeaderFeature() {
        super("Header", "头部 - 页面导航栏");
        this.titleBar = new TitleBar("MyApp - Dashboard", 60);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        titleBar.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("HeaderComponent 页面头部组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 头部
        sb.append("  ").append(titleBar.render()).append("\n\n");

        // 面包屑
        sb.append(colors.mutedFgAnsi()).append("  Home").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append(" > ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Dashboard").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append(" > ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.mutedFgAnsi()).append("Overview").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        titleBar.handleKey(key);
    }

    @Override
    public void reset() {
        titleBar.setTitle("MyApp - Dashboard");
    }
}
