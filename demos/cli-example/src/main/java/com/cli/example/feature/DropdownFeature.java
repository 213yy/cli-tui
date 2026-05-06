package com.cli.example.feature;

import com.cli.tui.component.DropdownComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 下拉选择功能 - 下拉菜单
 */
public class DropdownFeature extends FeatureAdapter {

    private final DropdownComponent dropdown;

    public DropdownFeature() {
        super("Dropdown", "下拉框 - 选项选择");
        this.dropdown = new DropdownComponent();
        dropdown.setItems(java.util.Arrays.asList(
            "China", "United States", "Japan", "Germany",
            "United Kingdom", "France", "Canada", "Australia"
        ));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        dropdown.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("DropdownComponent 下拉框组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 下拉框（保持合适宽度）
        dropdown.resize(Math.min(40, width), dropdown.getHeight());
        sb.append(dropdown.render()).append("\n\n");

        // 选中信息
        sb.append(colors.accentFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Selected: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(dropdown.getSelected()).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        dropdown.handleKey(key);
    }

    @Override
    public void reset() {
        dropdown.select(0);
    }
}
