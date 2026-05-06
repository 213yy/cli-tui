package com.cli.example.feature;

import com.cli.tui.component.Button;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 按钮功能 - 组合 Button 组件
 */
public class ButtonFeature extends FeatureAdapter {

    private int focusIdx = 0;
    private int lastAction = -1;
    private final List<Button> buttons = new ArrayList<>();

    public ButtonFeature() {
        super("Button", "按钮组件 - 操作控件");

        // 创建主要按钮
        buttons.add(new Button("Confirm"));
        buttons.add(new Button("Cancel"));
        buttons.add(new Button("Delete"));

        // 创建次要按钮
        buttons.add(new Button("Save"));
        buttons.add(new Button("Apply"));

        // 创建图标按钮
        buttons.add(new Button("<<"));
        buttons.add(new Button("<"));
        buttons.add(new Button("||"));
        buttons.add(new Button(">"));
        buttons.add(new Button(">>"));

        // 设置按钮点击行为
        for (int i = 0; i < buttons.size(); i++) {
            final int idx = i;
            buttons.get(i).setAction(() -> lastAction = idx);
        }
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ButtonComponent 按钮组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 主要按钮样式
        sb.append(colors.mutedFgAnsi()).append("Primary Buttons:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 第一行按钮
        sb.append("  ");
        for (int i = 0; i < 3; i++) {
            renderButton(sb, colors, buttons.get(i), i == focusIdx, lastAction == i, colors.goodFgAnsi());
            sb.append("  ");
        }
        sb.append("\n\n");

        // 次要按钮样式
        sb.append(colors.mutedFgAnsi()).append("Secondary Buttons:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 第二行按钮
        sb.append("  ");
        for (int i = 3; i < 5; i++) {
            renderButton(sb, colors, buttons.get(i), i == focusIdx, lastAction == i, colors.infoFgAnsi());
            sb.append("  ");
        }
        sb.append("\n\n");

        // 图标按钮
        sb.append(colors.mutedFgAnsi()).append("Icon Buttons:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append("  ");
        for (int i = 5; i < 10; i++) {
            renderButton(sb, colors, buttons.get(i), i == focusIdx, lastAction == i, colors.accentFgAnsi());
            sb.append("  ");
        }
        sb.append("\n\n");

        // 按钮状态说明
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        if (lastAction >= 0) {
            sb.append(colors.goodFgAnsi()).append("[OK] ").append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append(colors.fgAnsi()).append("Clicked: ").append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append(colors.accentFgAnsi()).append(buttons.get(lastAction).getLabel()).append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append("\n\n");
        }

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 移动  [Space/Enter] 点击  [R] 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    private void renderButton(StringBuilder sb, ThemeColors colors, Button button, boolean isFocus, boolean isPressed, String color) {
        if (isPressed) {
            sb.append(colors.highlightBgAnsi()).append(colors.highlightFgAnsi());
            sb.append("[").append(button.getLabel()).append("]");
        } else if (isFocus) {
            sb.append(colors.highlightBgAnsi()).append(colors.highlightFgBoldAnsi());
            sb.append("<").append(button.getLabel()).append(">");
        } else {
            sb.append(color).append("[").append(button.getLabel()).append("]");
        }
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            focusIdx = 0;
            lastAction = -1;
            return;
        }

        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            focusIdx = 5;  // 跳到图标按钮区
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            focusIdx = 0;  // 回到主要按钮
        } else if (key == ' ' || key == '\n' || key == '\r') {
            buttons.get(focusIdx).click();
            lastAction = focusIdx;
        } else if (key == com.cli.tui.input.KeyResolver.KEY_LEFT || key == 'h') {
            focusIdx = Math.max(0, focusIdx - 1);
        } else if (key == com.cli.tui.input.KeyResolver.KEY_RIGHT || key == 'l') {
            focusIdx = Math.min(9, focusIdx + 1);
        }
    }

    @Override
    public void reset() {
        focusIdx = 0;
        lastAction = -1;
    }
}