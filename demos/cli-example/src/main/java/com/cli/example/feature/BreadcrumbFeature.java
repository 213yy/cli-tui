package com.cli.example.feature;

import com.cli.tui.component.BreadcrumbComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 面包屑功能 - 路径导航
 */
public class BreadcrumbFeature extends FeatureAdapter {

    private final BreadcrumbComponent breadcrumb;

    public BreadcrumbFeature() {
        super("Breadcrumb", "面包屑 - 路径导航");
        this.breadcrumb = new BreadcrumbComponent();
        breadcrumb.addItem("Root");
        breadcrumb.addItem("Home");
        breadcrumb.addItem("Products");
        breadcrumb.addItem("Electronics");
        breadcrumb.addItem("Computers");
        breadcrumb.addItem("Laptops");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        breadcrumb.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("BreadcrumbComponent 面包屑导航演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 面包屑
        sb.append("  ").append(breadcrumb.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        breadcrumb.handleKey(key);
    }

    @Override
    public void reset() {
        // BreadcrumbComponent 没有 clear 方法
    }
}
