package com.cli.example.feature;

import com.cli.tui.component.GroupBox;
import com.cli.tui.component.TextComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 分组框功能 - 展示 GroupBox 组件的用法
 *
 * <p>创建 3 个不同主题的分组框，支持 ↑↓ 键切换选中状态，
 * 支持 R 键重置。</p>
 */
public class GroupBoxFeature extends FeatureAdapter {

    private int selectedIndex = 0;
    private final List<GroupBox> groupBoxes = new ArrayList<>();

    public GroupBoxFeature() {
        super("GroupBox", "分组框 - 带标题的边框容器");

        groupBoxes.add(createGroupBox("Settings", "Theme: Dark\nLanguage: zh-CN\nAuto-save: On"));
        groupBoxes.add(createGroupBox("Network", "Proxy: Disabled\nPort: 8080\nTimeout: 30s"));
        groupBoxes.add(createGroupBox("Security", "2FA: Enabled\nEncryption: AES-256\nSession: Active"));
    }

    private GroupBox createGroupBox(String title, String content) {
        GroupBox box = new GroupBox(30, 6);
        box.setTitle(title);
        box.setContent(new TextComponent(content));
        return box;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 自适应宽度，保持左右边距
        int boxW = Math.max(24, Math.min(40, width - 4));
        for (GroupBox box : groupBoxes) {
            box.theme(colors);
            box.resize(boxW, box.getHeight());
        }

        StringBuilder sb = new StringBuilder();

        // 页面标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("GroupBox 分组框组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 逐个渲染 GroupBox，选中项整体高亮
        for (int i = 0; i < groupBoxes.size(); i++) {
            GroupBox box = groupBoxes.get(i);
            String[] lines = box.render().split("\n", -1);
            boolean isSelected = (i == selectedIndex);

            for (String line : lines) {
                if (isSelected) {
                    sb.append(AnsiEscapes.REVERSE);
                }
                sb.append(line);
                if (isSelected) {
                    sb.append(AnsiEscapes.RESET);
                }
                sb.append("\n");
            }
            sb.append("\n");
        }

        // 操作提示
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("[↑/↓] 切换分组框  [R] 重置", width));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            reset();
            return;
        }

        if (key == KeyResolver.KEY_DOWN || key == 'j') {
            selectedIndex = (selectedIndex + 1) % groupBoxes.size();
        } else if (key == KeyResolver.KEY_UP || key == 'k') {
            selectedIndex = (selectedIndex - 1 + groupBoxes.size()) % groupBoxes.size();
        }
    }

    @Override
    public void reset() {
        selectedIndex = 0;
    }
}
