package com.cli.example.feature;

import com.cli.tui.component.StatusBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 页面底部功能 - Footer展示
 */
public class FooterFeature extends FeatureAdapter {

    private final StatusBar statusBar;

    public FooterFeature() {
        super("Footer", "底部 - 页面脚注");
        this.statusBar = new StatusBar(60);
        statusBar.setLeftText("© 2024 MyApp Inc.");
        statusBar.setRightText("v2.1.0");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        statusBar.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("FooterComponent 页面底部组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 底部
        sb.append("  ").append(statusBar.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        statusBar.handleKey(key);
    }

    @Override
    public void reset() {
        statusBar.setLeftText("© 2024 MyApp Inc.");
        statusBar.setRightText("v2.1.0");
    }
}
