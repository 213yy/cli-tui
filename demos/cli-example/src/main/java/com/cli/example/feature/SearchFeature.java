package com.cli.example.feature;

import com.cli.tui.component.SearchComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 搜索功能 - 组合 SearchComponent 组件
 */
public class SearchFeature extends FeatureAdapter {

    private final SearchComponent search;

    public SearchFeature() {
        super("Search", "搜索框 - 文本输入");
        this.search = new SearchComponent(30);
        this.search.setPlaceholder("Search...");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        search.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("SearchComponent 搜索框演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 搜索框
        sb.append("  ").append(search.render()).append("\n\n");

        // 当前输入
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Query: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append("\"").append(search.getQuery()).append("\"").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        search.handleKey(key);
    }

    @Override
    public void reset() {
        search.setQuery("");
    }
}