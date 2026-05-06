package com.cli.example.feature;

import com.cli.tui.component.SeparatorComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 分隔线功能 - SeparatorComponent 组件演示
 */
public class SeparatorFeature extends FeatureAdapter {

    private final SeparatorComponent hLine;
    private final SeparatorComponent hLineAccent;
    private final SeparatorComponent labeled;
    private final SeparatorComponent labeled2;
    private final SeparatorComponent vLine;

    public SeparatorFeature() {
        super("Separator", "分隔线 - 支持方向/标签/边框风格自适应");
        this.hLine = new SeparatorComponent();
        this.hLineAccent = new SeparatorComponent();
        this.labeled = new SeparatorComponent();
        this.labeled2 = new SeparatorComponent();
        this.vLine = new SeparatorComponent().direction(SeparatorComponent.Direction.VERTICAL);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        int lineW = Math.min(60, Math.max(20, width - 4));
        hLine.theme(colors);
        hLine.resize(lineW, 1);
        hLineAccent.theme(colors);
        hLineAccent.resize(lineW, 1);
        labeled.theme(colors);
        labeled.resize(lineW, 1);
        labeled.label("Section A");
        labeled2.theme(colors);
        labeled2.resize(lineW, 1);
        labeled2.label("详细信息");
        vLine.theme(colors);
        vLine.resize(1, Math.min(8, height - 10));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Separator 分隔线组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("自适应当前边框风格，支持标签和垂直方向", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 1. 纯水平线
        sb.append(colors.fgAnsi()).append("纯水平分隔线：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append(hLine.render()).append("\n\n");

        // 2. 带标签的分隔线
        sb.append(colors.fgAnsi()).append("带标签分隔线：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append(labeled.render()).append("\n");
        sb.append("  内容区域 A\n");
        sb.append(labeled2.render()).append("\n");
        sb.append("  内容区域 B\n\n");

        // 3. 垂直分隔线演示
        sb.append(colors.fgAnsi()).append("垂直分隔线（双栏布局）：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        String[] left = {"左侧栏", "项目 1", "项目 2", "项目 3"};
        String[] right = {"右侧栏", "详情 1", "详情 2", "详情 3"};
        String vRendered = vLine.render();
        String[] vLines = vRendered.split("\n", -1);
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            String l = i < left.length ? left[i] : "";
            String r = i < right.length ? right[i] : "";
            String v = i < vLines.length ? vLines[i] : " ";
            sb.append(String.format(" %-12s %s %-12s", l, v, r)).append("\n");
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        // 无交互
    }
}
