package com.cli.example.feature;

import com.cli.tui.component.CheckListBox;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;

import java.util.List;

/**
 * 复选列表框功能示例 - 展示带复选框的多选列表交互
 */
public class CheckListBoxFeature extends FeatureAdapter {

    // 模拟权限选项数据
    private static final String[] PERMISSIONS = {
        "读权限",
        "写权限",
        "删除权限",
        "执行权限",
        "修改权限",
        "共享权限",
        "审计权限",
        "备份权限",
        "导出权限",
        "管理权限"
    };

    public CheckListBoxFeature() {
        super("CheckListBox", "复选列表 - 每行带复选框的多选列表");

        CheckListBox checkListBox = new CheckListBox(40, 12);
        for (String perm : PERMISSIONS) {
            checkListBox.addItem(perm);
        }
        this.component = checkListBox;
    }

    @Override
    protected String doRender(int width, int height, com.cli.tui.theme.ThemeColors colors) {
        CheckListBox checkListBox = (CheckListBox) component;
        checkListBox.setTheme(colors);
        checkListBox.resize(Math.min(50, width), Math.min(14, height - 3));

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("CheckListBox 复选列表组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n");

        // 复选列表框
        sb.append(checkListBox.render());

        // 状态统计行
        String selectedLabel = checkListBox.getSelectedLabel();
        List<String> checkedLabels = checkListBox.getCheckedLabels();
        int checkedCount = checkedLabels.size();
        int totalCount = PERMISSIONS.length;

        String statusText = String.format("  当前选中: %s  |  已勾选: %d/%d 项",
            selectedLabel != null ? selectedLabel : "-",
            checkedCount,
            totalCount);

        // 截断状态文本以适应宽度
        int maxStatusWidth = width - 2;
        int statusDisplayWidth = AnsiUtils.displayWidth(statusText);
        if (statusDisplayWidth > maxStatusWidth) {
            statusText = AnsiUtils.truncateToWidth(statusText, maxStatusWidth);
        }

        sb.append("\n");
        sb.append(colors.infoFgAnsi()).append(statusText).append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (component == null) {
            return;
        }

        // 委托给 CheckListBox 组件处理上下移动和空格切换
        boolean handled = component.handleKey(key);
        if (handled) {
            return;
        }

        // 额外快捷键：r 重置
        if (key == 'r' || key == 'R') {
            ((CheckListBox) component).clearSelection();
        }
    }

    @Override
    public void reset() {
        if (component instanceof CheckListBox checkListBox) {
            checkListBox.clearSelection();
        }
    }

    @Override
    public String getKeyHint() {
        return "↑↓ 移动 | Space 切换勾选 | R 重置";
    }
}
