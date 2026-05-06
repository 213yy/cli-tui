package com.cli.example.feature;

import com.cli.tui.component.TaskDialog;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

/**
 * 任务对话框功能示例 - 展示 TaskDialog 组件的用法
 *
 * <p>模拟 "保存更改" 场景，支持命令链接选择、按钮操作、扩展信息展开/收起。</p>
 */
public class TaskDialogFeature extends FeatureAdapter {

    private TaskDialog taskDialog;
    private String feedback = "";
    private boolean cancelled = false;

    public TaskDialogFeature() {
        super("TaskDialog", "任务对话框 - 现代富文本对话框");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 初始化或更新对话框
        if (taskDialog == null || cancelled) {
            taskDialog = createTaskDialog();
        }

        int dialogW = Math.min(60, Math.max(40, width - 4));
        taskDialog.resize(dialogW, 20);
        taskDialog.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 页面标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("TaskDialog 任务对话框组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 渲染对话框（居中）
        String[] lines = taskDialog.render().split("\n", -1);
        for (String line : lines) {
            sb.append(AnsiUtils.centerText(line, width));
            sb.append("\n");
        }

        sb.append("\n");

        // 操作反馈
        if (!feedback.isEmpty()) {
            sb.append(colors.accentFgAnsi()).append(AnsiEscapes.BOLD);
            sb.append(AnsiUtils.centerText(feedback, width));
            sb.append(AnsiEscapes.RESET).append("\n\n");
        }

        // 按键提示
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("[↑/↓] 移动选择  [Enter] 确认  [ESC] 取消  [E] 展开/收起详情", width));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    /**
     * 创建模拟 "保存更改" 场景的 TaskDialog
     */
    private TaskDialog createTaskDialog() {
        TaskDialog dialog = new TaskDialog("Save Changes", 56, 18);
        dialog.setMainInstruction("Do you want to save changes to document.txt?");
        dialog.setContent("Your changes will be lost if you don't save them.");
        dialog.addCommandLink("Save", "Save the file and overwrite the existing content.");
        dialog.addCommandLink("Save a copy", "Save to a new file without changing the original.");
        dialog.addCommandLink("Don't Save", "Discard all changes and close the document.");
        dialog.addButton("Cancel");
        dialog.setFooter("You can also use Ctrl+S to save quickly.");
        dialog.setExpandedInfo("File path: /home/user/docs/document.txt\nLast saved: 2026-04-30 10:00");
        dialog.setShowExpanded(false);

        // 选择回调
        dialog.onSelect(idx -> {
            int linkCount = 3; // Save, Save a copy, Don't Save
            if (idx < linkCount) {
                feedback = "选择了: " + switch (idx) {
                    case 0 -> "Save";
                    case 1 -> "Save a copy";
                    case 2 -> "Don't Save";
                    default -> "Unknown";
                };
            } else {
                feedback = "点击了按钮: Cancel";
            }
        });

        // 取消回调
        dialog.onCancel(() -> {
            feedback = "操作已取消 (ESC)";
            cancelled = true;
        });

        return dialog;
    }

    @Override
    public void handleKey(int key) {
        if (taskDialog == null) {
            return;
        }

        // ESC 取消后，按任意键重新打开
        if (cancelled) {
            cancelled = false;
            feedback = "";
            return;
        }

        boolean handled = taskDialog.handleKey(key);
        if (handled) {
            return;
        }

        // 额外的快捷键
        if (key == 'e' || key == 'E') {
            taskDialog.toggleExpanded();
        } else if (key == KeyResolver.KEY_UP) {
            int idx = taskDialog.getSelectedIndex();
            if (idx > 0) {
                taskDialog.setSelectedIndex(idx - 1);
            }
        } else if (key == KeyResolver.KEY_DOWN) {
            int idx = taskDialog.getSelectedIndex();
            int total = taskDialog.getSelectableCount();
            if (idx < total - 1) {
                taskDialog.setSelectedIndex(idx + 1);
            }
        } else if (key == '\n' || key == '\r') {
            // Enter 已在组件内处理，这里可留空
        } else if (key == 27) {
            // ESC 已在组件内处理
        }
    }

    @Override
    public void reset() {
        taskDialog = null;
        feedback = "";
        cancelled = false;
    }

    @Override
    public String getKeyHint() {
        return "↑↓ 移动 | Enter 确认 | ESC 取消 | E 展开详情";
    }
}
