package com.cli.example.feature;

import com.cli.tui.component.Flyout;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 弹出菜单功能 - Flyout 组件演示
 */
public class FlyoutFeature extends FeatureAdapter {

    private final Flyout flyout;
    private boolean showFlyout = false;

    public FlyoutFeature() {
        super("Flyout", "弹出菜单 - 点击后弹出的操作面板");
        this.flyout = new Flyout(35, 8);
        flyout.addItem("打开", "📂", "Ctrl+O")
              .addItem("保存", "💾", "Ctrl+S")
              .addItem("另存为", "💾", "Ctrl+Shift+S")
              .addSeparator()
              .addItem("复制", "📋", "Ctrl+C")
              .addItem("粘贴", "📋", "Ctrl+V")
              .addSeparator()
              .addItem("删除", "🗑", "Del", false)
              .visible(false);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        flyout.theme(colors);
        flyout.resize(Math.min(35, Math.max(25, width - 4)), Math.min(8, height - 4));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Flyout 弹出菜单演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Enter: 打开菜单  ↑↓: 选择  ESC: 关闭", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        if (showFlyout) {
            sb.append(flyout.render()).append("\n");
        } else {
            sb.append(colors.fgAnsi()).append("按 Enter 打开弹出菜单...").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (showFlyout) {
            flyout.handleKey(key);
            if (key == 27) {
                showFlyout = false;
            }
        } else {
            if (key == '\n' || key == '\r' || key == ' ') {
                showFlyout = true;
                flyout.visible(true);
            }
        }
    }

    @Override
    public void reset() {
        showFlyout = false;
        flyout.visible(false);
    }
}
