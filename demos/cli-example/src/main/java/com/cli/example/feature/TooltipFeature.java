package com.cli.example.feature;

import com.cli.tui.component.TooltipComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 工具提示功能 - 悬浮提示展示
 */
public class TooltipFeature extends FeatureAdapter {

    private final TooltipComponent tooltip;
    private final String[] items = {"File", "Edit", "View", "Run", "Terminal", "Help"};

    public TooltipFeature() {
        super("Tooltip", "工具提示 - 悬浮说明");
        this.tooltip = new TooltipComponent("新建、打开、保存文件");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        tooltip.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TooltipComponent 工具提示组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 菜单示例
        sb.append(colors.mutedFgAnsi()).append("Menu Bar:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n  ");

        for (String item : items) {
            sb.append(colors.fgAnsi()).append("  ").append(item).append("  ").append(com.cli.tui.core.AnsiEscapes.RESET);
        }
        sb.append("\n\n");

        // 工具提示（保持合适宽度）
        tooltip.resize(Math.min(40, width), tooltip.getHeight());
        sb.append(tooltip.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        tooltip.handleKey(key);
    }

    @Override
    public void reset() {
        tooltip.setText("新建、打开、保存文件");
    }
}
