package com.cli.example.feature;

import com.cli.tui.component.PaginationComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 分页功能 - 组合 PaginationComponent 组件
 */
public class PaginationFeature extends FeatureAdapter {

    private final PaginationComponent pagination;

    public PaginationFeature() {
        super("Pagination", "分页 - 数据导航");

        // 创建分页组件
        this.pagination = new PaginationComponent(60);
        this.pagination.setTotalItems(250);
        this.pagination.setCurrentPage(1);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题
        pagination.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("PaginationComponent 分页组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 统计信息
        int currentPage = pagination.getCurrentPage();
        int pageSize = 10;
        int startItem = (currentPage - 1) * pageSize + 1;
        int endItem = Math.min(currentPage * pageSize, 250);

        sb.append(colors.mutedFgAnsi()).append("Showing ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append(startItem).append("-").append(endItem).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.mutedFgAnsi()).append(" of ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(250).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.mutedFgAnsi()).append(" items").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 分页控制器
        sb.append(pagination.render()).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 移动  [h/l] 切换页  [1-5] 跳转  [R] 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        pagination.handleKey(key);
    }

    @Override
    public void reset() {
        pagination.setCurrentPage(1);
    }
}