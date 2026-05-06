package com.cli.example.feature;

import com.cli.tui.component.PropertyGrid;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 属性表格功能 - PropertyGrid 组件演示
 * 展示键值对属性表格，支持分组、选中和编辑
 */
public class PropertyGridFeature extends FeatureAdapter {

    private final PropertyGrid propertyGrid;
    private String lastAction = "";

    public PropertyGridFeature() {
        super("PropertyGrid", "属性表格 - 键值对编辑器");
        this.propertyGrid = createPropertyGrid();
    }

    private PropertyGrid createPropertyGrid() {
        PropertyGrid grid = new PropertyGrid(50, 14);

        // Basic Info 分组属性
        grid.addProperty("Name", "John Doe", true, "Basic Info");
        grid.addProperty("Email", "john.doe@example.com", true, "Basic Info");
        grid.addProperty("Role", "Administrator", false, "Basic Info");
        grid.addProperty("Department", "Engineering", false, "Basic Info");
        grid.addProperty("Phone", "+1 555-0123", true, "Basic Info");

        // System 分组属性
        grid.addProperty("Status", "Active", false, "System");
        grid.addProperty("Created", "2024-01-15 09:30", false, "System");
        grid.addProperty("Last Login", "2026-04-30 08:15", false, "System");
        grid.addProperty("User ID", "usr_8f2a9c1d", false, "System");
        grid.addProperty("Version", "v2.4.1", false, "System");

        return grid;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        propertyGrid.theme(colors);
        propertyGrid.resize(Math.min(60, width), Math.min(14, height));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("PropertyGrid 属性表格组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 属性表格
        sb.append(propertyGrid.render()).append("\n");

        // 操作提示
        if (!lastAction.isEmpty()) {
            sb.append(colors.goodFgAnsi()).append("  >> ").append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append(colors.fgAnsi()).append(lastAction).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");
        }

        // 底部选中属性说明
        PropertyGrid.Property selected = propertyGrid.getSelectedProperty();
        if (selected != null) {
            sb.append(colors.mutedFgAnsi());
            sb.append("  选中: ").append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append(colors.accentFgAnsi()).append(selected.name).append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append(colors.mutedFgAnsi()).append(" = ").append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append(colors.fgAnsi()).append(selected.value).append(com.cli.tui.core.AnsiEscapes.RESET);
            if (selected.editable) {
                sb.append(colors.goodFgAnsi()).append(" [可编辑]").append(com.cli.tui.core.AnsiEscapes.RESET);
            } else {
                sb.append(colors.mutedFgAnsi()).append(" [只读]").append(com.cli.tui.core.AnsiEscapes.RESET);
            }
            sb.append("\n");
        }

        // 快捷键提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText(
            "[j/k 或 ↑↓] 移动  [Enter] 编辑  [ESC] 取消编辑  [R] 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        boolean handled = propertyGrid.handleKey(key);
        if (handled) {
            if (propertyGrid.isEditing()) {
                lastAction = "正在编辑: " + propertyGrid.getSelectedProperty().name;
            } else {
                PropertyGrid.Property p = propertyGrid.getSelectedProperty();
                if (p != null) {
                    lastAction = "选中: " + p.name + " = " + p.value;
                }
            }
        }

        if (key == 'r' || key == 'R') {
            reset();
            lastAction = "已重置";
        }
    }

    @Override
    public void reset() {
        // 清空当前属性并重新添加初始值
        propertyGrid.clear();
        PropertyGrid fresh = createPropertyGrid();
        for (int i = 0; i < fresh.getPropertyCount(); i++) {
            PropertyGrid.Property p = fresh.getProperty(i);
            if (p != null) {
                propertyGrid.addProperty(p.name, p.value, p.editable, p.category);
            }
        }
        lastAction = "";
    }
}
