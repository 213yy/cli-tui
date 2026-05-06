package com.cli.example.feature;

import com.cli.tui.component.AlertComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 警告提示功能 - 组合 AlertComponent 组件
 */
public class AlertFeature extends FeatureAdapter {

    private int selectedAlert = 0;
    private final List<AlertComponent> alerts = new ArrayList<>();

    public AlertFeature() {
        super("Alert", "警告提示 - 消息警示");

        // 创建警告组件
        alerts.add(new AlertComponent(50).setType(AlertComponent.Type.SUCCESS).setTitle("操作成功").setMessage("您的数据已成功保存到服务器。"));
        alerts.add(new AlertComponent(50).setType(AlertComponent.Type.INFO).setTitle("信息提示").setMessage("系统将在今晚 23:00 进行维护更新。"));
        alerts.add(new AlertComponent(50).setType(AlertComponent.Type.WARNING).setTitle("警告").setMessage("您的密码强度较弱，建议修改为更强的密码。"));
        alerts.add(new AlertComponent(50).setType(AlertComponent.Type.ERROR).setTitle("错误").setMessage("网络连接失败，请检查您的网络设置。"));
        alerts.add(new AlertComponent(50).setType(AlertComponent.Type.INFO).setTitle("小贴士").setMessage("使用 Ctrl+S 可以快速保存当前内容。"));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题并自适应宽度
        int alertW = Math.min(60, Math.max(20, width - 4));
        for (AlertComponent alert : alerts) {
            alert.theme(colors);
            alert.resize(alertW, alert.getHeight());
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("AlertComponent 警告提示组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 警告类型说明
        sb.append(colors.mutedFgAnsi()).append("Alert Types:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 渲染所有警告
        for (int i = 0; i < alerts.size(); i++) {
            if (i == selectedAlert) {
                sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
            }
            sb.append(alerts.get(i).render());
            sb.append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append("\n");
        }

        // 当前选中详情
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        AlertComponent current = alerts.get(selectedAlert);
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("选中类型: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(current.render().contains("✓") ? colors.goodFgAnsi() :
                current.render().contains("⚠") ? colors.warningFgAnsi() :
                current.render().contains("✗") ? colors.errorFgAnsi() : colors.infoFgAnsi());
        sb.append(current.getType().name()).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(" | ").append(colors.mutedFgAnsi()).append(current.getTitle()).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 切换提示  [1-5] 直接选择", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedAlert = (selectedAlert + 1) % alerts.size();
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedAlert = (selectedAlert - 1 + alerts.size()) % alerts.size();
        } else if (key >= '1' && key <= '5') {
            selectedAlert = key - '1';
        }
    }

    @Override
    public void reset() {
        selectedAlert = 0;
    }
}