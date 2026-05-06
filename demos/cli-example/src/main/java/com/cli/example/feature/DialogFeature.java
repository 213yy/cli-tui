package com.cli.example.feature;

import com.cli.tui.component.Dialog;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 对话框功能 - 组合 Dialog 组件
 */
public class DialogFeature extends FeatureAdapter {

    // 对话框状态: 0=确认删除, 1=输入对话框, 2=消息提示
    private int dialogMode = 0;
    private boolean showDialog = true;
    private String inputText = "";

    public DialogFeature() {
        super("Dialog", "对话框 - 弹窗与确认");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("DialogComponent 对话框组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 对话框类型切换（仅做UI提示，不渲染到对话框）
        String[] modes = {"[1] Confirm", "[2] Input", "[3] Message"};
        sb.append(colors.mutedFgAnsi()).append("Dialog Types: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        for (int i = 0; i < modes.length; i++) {
            if (i == dialogMode) {
                sb.append(colors.accentFgAnsi()).append(modes[i]).append(com.cli.tui.core.AnsiEscapes.RESET);
            } else {
                sb.append(colors.mutedFgAnsi()).append(modes[i]).append(com.cli.tui.core.AnsiEscapes.RESET);
            }
            if (i < modes.length - 1) sb.append("  ");
        }
        sb.append("\n\n");

        if (!showDialog) {
            sb.append(colors.goodFgAnsi()).append("  [OK] Dialog closed!").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
            sb.append(colors.mutedFgAnsi()).append("  Press any key to reopen").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
            return sb.toString();
        }

        // 根据模式渲染不同对话框
        switch (dialogMode) {
            case 0 -> renderConfirmDialog(sb, colors, width);
            case 1 -> renderInputDialog(sb, colors, width);
            case 2 -> renderMessageDialog(sb, colors, width);
        }

        return sb.toString();
    }

    private void renderConfirmDialog(StringBuilder sb, ThemeColors colors, int width) {
        Dialog dialog = new Dialog("! Confirm Delete", 45, 8);
        dialog.theme(colors);
        dialog.addButton("Yes", idx -> showDialog = false);
        dialog.addButton("No", idx -> showDialog = false);
        sb.append(dialog.render());
    }

    private void renderInputDialog(StringBuilder sb, ThemeColors colors, int width) {
        Dialog dialog = new Dialog("Input Dialog", 45, 8);
        dialog.theme(colors);
        dialog.addButton("Confirm", idx -> showDialog = false);
        dialog.addButton("Cancel", idx -> showDialog = false);
        sb.append(dialog.render());
        sb.append("\n").append(colors.mutedFgAnsi()).append("Enter text: ").append(inputText).append("_").append(com.cli.tui.core.AnsiEscapes.RESET);
    }

    private void renderMessageDialog(StringBuilder sb, ThemeColors colors, int width) {
        Dialog dialog = new Dialog("Message", 45, 8);
        dialog.theme(colors);
        dialog.addButton("OK", idx -> showDialog = false);
        sb.append(dialog.render());
    }

    @Override
    public void handleKey(int key) {
        if (!showDialog) {
            showDialog = true;
            dialogMode = 0;
            return;
        }

        if (key == 27) {  // ESC
            showDialog = false;
            return;
        }

        char c = Character.toLowerCase((char) key);

        if (c == '1') {
            dialogMode = 0;
        } else if (c == '2') {
            dialogMode = 1;
        } else if (c == '3') {
            dialogMode = 2;
        } else if (c == 'y' && dialogMode == 0) {
            showDialog = false;
        } else if (c == 'n' && dialogMode == 0) {
            showDialog = false;
        } else if ((key == '\n' || key == '\r') && dialogMode == 1) {
            showDialog = false;
        } else if (c == 'o' && dialogMode == 2) {
            showDialog = false;
        } else if (dialogMode == 1 && inputText.length() < 20) {
            if (key >= 32 && key < 127) {
                inputText += (char) key;
            } else if (key == 8 && !inputText.isEmpty()) {
                inputText = inputText.substring(0, inputText.length() - 1);
            }
        }
    }

    @Override
    public void reset() {
        dialogMode = 0;
        showDialog = true;
        inputText = "";
    }
}