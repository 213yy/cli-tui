package com.cli.example.feature;

import com.cli.tui.component.TreeComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 树形功能 - 显示选中内容
 */
public class TreeFeature extends FeatureAdapter {

    private final TreeComponent tree;

    public TreeFeature() {
        super("Tree", "树形组件 - 层级数据展示");
        this.tree = new TreeComponent(60, 15);
        // 模拟文件树结构
        tree.addNode("[D] src/main/java", true);
        tree.addNode("  +-- [F] Main.java", false);
        tree.addNode("  +-- [F] App.java", false);
        tree.addNode("  +-- [D] com/cli", true);
        tree.addNode("  |   +-- [D] core", false);
        tree.addNode("  |   |   +-- [F] Provider.java", false);
        tree.addNode("  |   |   +-- [F] Parser.java", false);
        tree.addNode("  |   +-- [D] tui", false);
        tree.addNode("  |   |   +-- [F] Component.java", false);
        tree.addNode("  |   |   +-- [F] TableComponent.java", false);
        tree.addNode("  |   +-- [D] util", false);
        tree.addNode("  +-- [D] resources", false);
        tree.addNode("  +-- [F] pom.xml", false);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TreeComponent 树形组件演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 树形（设置主题）
        tree.theme(colors);
        sb.append(tree.render()).append("\n\n");

        // 选中数据信息
        String selectedPath = tree.getSelectedNodeLabel();
        String selectedInfo = selectedPath != null ? selectedPath : "无选中项";

        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, width - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("选中: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(selectedInfo).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 移动  [Space/Enter] 展开/折叠  [R] 重置", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            // 重置：回到第一个节点
            while (tree.getSelectedIndex() > 0) {
                tree.handleKey('k');
            }
            return;
        }
        tree.handleKey(key);
    }

    @Override
    public void reset() {
        // 重置：回到第一个节点
        while (tree.getSelectedIndex() > 0) {
            tree.handleKey('k');
        }
    }
}
