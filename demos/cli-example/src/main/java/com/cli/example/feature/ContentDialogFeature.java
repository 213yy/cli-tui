package com.cli.example.feature;

import com.cli.tui.component.ContentDialog;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 内容对话框功能 - ContentDialog 组件演示
 */
public class ContentDialogFeature extends FeatureAdapter {

    private final ContentDialog dialog;
    private boolean showDialog = false;

    public ContentDialogFeature() {
        super("ContentDialog", "内容对话框 - Win11 风格居中弹窗");
        this.dialog = new ContentDialog(50, 10);
        dialog.title("确认删除")
              .message("确定要删除选中的 3 个项目吗？\n此操作不可撤销。")
              .addButton("取消", false)
              .addButton("删除", true)
              .visible(false);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        dialog.theme(colors);
        dialog.resize(Math.min(50, Math.max(30, width - 4)), Math.min(10, height - 4));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ContentDialog 内容对话框演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Enter: 打开对话框  ← →: 切换按钮  ESC: 关闭", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        if (showDialog) {
            sb.append(dialog.render()).append("\n");
        } else {
            sb.append(colors.fgAnsi()).append("按 Enter 打开对话框...").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (showDialog) {
            dialog.handleKey(key);
            if (key == 27 || key == '\n' || key == '\r' || key == ' ') {
                showDialog = false;
            }
        } else {
            if (key == '\n' || key == '\r' || key == ' ') {
                showDialog = true;
                dialog.visible(true);
            }
        }
    }

    @Override
    public void reset() {
        showDialog = false;
        dialog.visible(false);
    }
}
