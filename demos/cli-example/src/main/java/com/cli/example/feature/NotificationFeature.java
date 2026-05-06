package com.cli.example.feature;

import com.cli.tui.component.NotificationComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 通知功能 - Toast 通知展示
 */
public class NotificationFeature extends FeatureAdapter {

    private final NotificationComponent notification;

    public NotificationFeature() {
        super("Notification", "通知 - Toast消息展示");
        this.notification = new NotificationComponent("文件已保存到服务器");
        notification.setType(NotificationComponent.Type.SUCCESS);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        notification.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("NotificationComponent 通知组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 通知类型示例
        sb.append("  ");
        sb.append(colors.goodFgAnsi()).append("[OK] Success").append(com.cli.tui.core.AnsiEscapes.RESET).append("  ");
        sb.append(colors.infoFgAnsi()).append("[i] Info").append(com.cli.tui.core.AnsiEscapes.RESET).append("  ");
        sb.append(colors.warningFgAnsi()).append("[!] Warning").append(com.cli.tui.core.AnsiEscapes.RESET).append("  ");
        sb.append(colors.errorFgAnsi()).append("[X] Error").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 通知（保持合适宽度）
        notification.resize(Math.min(50, width), notification.getHeight());
        sb.append(notification.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        notification.handleKey(key);
    }

    @Override
    public void reset() {
        // NotificationComponent 没有 setter 方法，需要重建
    }
}
