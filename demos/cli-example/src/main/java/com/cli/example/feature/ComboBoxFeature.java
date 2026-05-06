package com.cli.example.feature;

import com.cli.tui.component.ComboBox;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * ComboBox 组合框功能示例
 * 演示可编辑下拉选择器的收起与展开状态切换
 */
public class ComboBoxFeature extends FeatureAdapter {

    private final ComboBox comboBox;

    public ComboBoxFeature() {
        super("ComboBox", "组合框 - 可编辑的下拉选择器");
        this.comboBox = new ComboBox();
        comboBox.addItem("Java", "Python", "Go", "Rust", "TypeScript");
        comboBox.setInputText("Java");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        comboBox.theme(colors);
        comboBox.resize(Math.min(40, width), comboBox.getHeight());

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("ComboBox 组合框组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 状态标签
        String stateLabel = comboBox.isExpanded() ? "[展开状态]" : "[收起状态]";
        sb.append(colors.accentFgAnsi()).append("  ").append(stateLabel)
            .append(AnsiEscapes.RESET).append("\n");

        // 组合框
        sb.append(comboBox.render()).append("\n\n");

        // 操作提示
        sb.append(colors.mutedFgAnsi());
        sb.append("  操作提示: ↓ 展开列表  ↑/↓ 移动选择  Enter 确认  ESC 收起");
        sb.append(AnsiEscapes.RESET).append("\n");
        sb.append(colors.mutedFgAnsi());
        sb.append("             可直接输入字符  Backspace 删除字符");
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 当前选中值
        sb.append(colors.fgAnsi()).append("  当前值: ").append(AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(comboBox.getSelectedValue())
            .append(AnsiEscapes.RESET).append("\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        comboBox.handleKey(key);
    }

    @Override
    public void reset() {
        comboBox.setInputText("Java");
        comboBox.setExpanded(false);
        comboBox.setFocused(true);
    }
}
