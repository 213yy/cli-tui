package com.cli.example.feature;

import com.cli.tui.component.Divider;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 分隔线功能 - 各种样式分隔线
 */
public class DividerFeature extends FeatureAdapter {

    private final Divider divider;

    public DividerFeature() {
        super("Divider", "分隔线 - 内容分组");
        this.divider = new Divider();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        divider.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("DividerComponent 分隔线组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 分隔线（占满整行宽度）
        divider.resize(width, 1);
        sb.append(divider.render()).append("\n\n");

        // 标题分隔
        sb.append(colors.titleFgAnsi()).append("Header Title").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append(divider.render()).append("\n\n");

        // 面包屑分隔
        sb.append(colors.mutedFgAnsi()).append("Home").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append(" > ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.mutedFgAnsi()).append("Products").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append(" > ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Details").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        divider.handleKey(key);
    }
}
