package com.cli.example.feature;

import com.cli.tui.component.CommandBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 命令栏功能 - CommandBar 组件演示
 */
public class CommandBarFeature extends FeatureAdapter {

    private final CommandBar commandBar;

    public CommandBarFeature() {
        super("CommandBar", "命令栏 - Win11 风格顶部操作栏");
        this.commandBar = new CommandBar(60);
        commandBar.addCommand("新建", "Ctrl+N")
                 .addCommand("复制", "Ctrl+C")
                 .addCommand("粘贴", "Ctrl+V")
                 .addCommand("删除", "Del", false)
                 .addCommand("刷新", "F5")
                 .addCommand("设置", "");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        commandBar.theme(colors);
        commandBar.resize(Math.min(60, Math.max(30, width - 4)), 1);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("CommandBar 命令栏演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("← →: 切换命令  Enter: 执行", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.fgAnsi()).append("操作栏：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append(commandBar.render()).append("\n\n");

        sb.append(colors.mutedFgAnsi()).append("说明：").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append("  • 带快捷键的操作命令\n");
        sb.append("  • 选中项反显高亮\n");
        sb.append("  • 不可用命令置灰显示");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        commandBar.handleKey(key);
    }
}
