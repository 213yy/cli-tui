package com.cli.example.feature;

import com.cli.tui.component.ToggleComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 开关功能 - 组合 ToggleComponent 组件
 */
public class ToggleFeature extends FeatureAdapter {

    private int focusIdx = 0;
    private final List<ToggleComponent> toggles = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();

    public ToggleFeature() {
        super("Toggle", "开关 - 布尔值切换");

        // 创建开关组件
        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Wi-Fi");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Bluetooth");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Airplane Mode");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Mobile Hotspot");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("VPN");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Notifications");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Dark Mode");

        toggles.add(new ToggleComponent().setLabel("ON", "OFF"));
        labels.add("Auto Save");

        // 设置初始状态
        toggles.get(0).setChecked(true);  // Wi-Fi
        toggles.get(3).setChecked(true);  // Hotspot
        toggles.get(5).setChecked(true);  // Notifications
        toggles.get(7).setChecked(true);  // Auto Save
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ToggleComponent 开关组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 系统设置
        sb.append(colors.mutedFgAnsi()).append("System Settings:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        for (int i = 0; i < 4; i++) {
            renderToggle(sb, colors, i);
        }

        sb.append("\n");
        sb.append(colors.mutedFgAnsi()).append("App Settings:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        for (int i = 4; i < 8; i++) {
            renderToggle(sb, colors, i);
        }

        sb.append("\n");
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 状态统计
        int onCount = countEnabled();
        sb.append("  ");
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("已启用: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(onCount).append("/8").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.mutedFgAnsi()).append(" 项功能").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 移动  [Space/Enter] 切换  [R] 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    private void renderToggle(StringBuilder sb, ThemeColors colors, int idx) {
        ToggleComponent toggle = toggles.get(idx);
        boolean isFocus = (idx == focusIdx);

        sb.append("  ");
        if (isFocus) {
            sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi()).append("> ");
        } else {
            sb.append(colors.mutedFgAnsi()).append("o ");
        }

        sb.append(toggle.render()).append(" ");
        sb.append(colors.fgAnsi()).append(labels.get(idx)).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n");
    }

    private int countEnabled() {
        int count = 0;
        for (ToggleComponent t : toggles) {
            if (t.isChecked()) count++;
        }
        return count;
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            reset();
            return;
        }

        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            focusIdx = (focusIdx + 1) % 8;
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            focusIdx = (focusIdx - 1 + 8) % 8;
        } else if (key == ' ' || key == '\n' || key == '\r') {
            toggles.get(focusIdx).toggle();
        }
    }

    @Override
    public void reset() {
        focusIdx = 0;
        for (int i = 0; i < toggles.size(); i++) {
            toggles.get(i).setChecked(false);
        }
        // 恢复初始状态
        toggles.get(0).setChecked(true);  // Wi-Fi
        toggles.get(3).setChecked(true);  // Hotspot
        toggles.get(5).setChecked(true);  // Notifications
        toggles.get(7).setChecked(true);  // Auto Save
    }
}