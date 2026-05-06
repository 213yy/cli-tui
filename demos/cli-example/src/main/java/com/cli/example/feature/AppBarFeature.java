package com.cli.example.feature;

import com.cli.tui.component.AppBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 底部命令栏功能 - AppBar 组件演示
 */
public class AppBarFeature extends FeatureAdapter {

    private final AppBar appBar;

    public AppBarFeature() {
        super("AppBar", "底部命令栏 - 移动端风格底部操作区");
        this.appBar = new AppBar(60);
        appBar.addAction("返回", "←")
              .addAction("首页", "🏠")
              .addPrimaryAction("保存", "💾")
              .addAction("分享", "↗")
              .addAction("更多", "⋮");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        appBar.theme(colors);
        appBar.resize(Math.min(60, Math.max(30, width - 4)), 1);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("AppBar 底部命令栏演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("← →: 切换操作  Enter: 执行", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.fgAnsi()).append("底部操作栏：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append(appBar.render()).append("\n\n");

        sb.append(colors.mutedFgAnsi()).append("说明：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append("  • 主操作按钮高亮显示\n");
        sb.append("  • 支持图标 + 文本\n");
        sb.append("  • 底部固定布局");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        appBar.handleKey(key);
    }
}
