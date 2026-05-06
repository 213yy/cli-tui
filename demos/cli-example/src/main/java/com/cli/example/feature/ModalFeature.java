package com.cli.example.feature;

import com.cli.tui.component.ModalComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 模态框功能 - 模态对话框
 */
public class ModalFeature extends FeatureAdapter {

    private final ModalComponent modal;

    public ModalFeature() {
        super("Modal", "模态框 - 模态对话框");
        this.modal = new ModalComponent("确认操作", 40, 5);
        modal.setMessage("确定要执行此操作吗？");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        modal.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ModalComponent 模态框组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 背景内容提示
        sb.append(colors.mutedFgAnsi()).append("  [背景内容 - 已遮罩]").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 模态框（保持合适宽度）
        modal.resize(Math.min(50, width), modal.getHeight());
        sb.append(modal.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        modal.handleKey(key);
    }

    @Override
    public void reset() {
        // ModalComponent 没有 setter 方法，需要重建
    }
}
