package com.cli.example.feature;

import com.cli.tui.component.Toast;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * Toast 气泡通知功能示例
 * 展示4种类型通知，支持键盘切换
 */
public class ToastFeature extends FeatureAdapter {

    private int selectedIndex = 0;
    private final List<Toast> toasts = new ArrayList<>();

    public ToastFeature() {
        super("Toast", "气泡通知 - 临时弹出提示");

        // 创建4种类型的 Toast 实例
        toasts.add(new Toast("操作成功完成", Toast.Type.SUCCESS, 3000));
        toasts.add(new Toast("系统信息提示", Toast.Type.INFO, 3000));
        toasts.add(new Toast("请注意警告内容", Toast.Type.WARNING, 3000));
        toasts.add(new Toast("发生错误，请重试", Toast.Type.ERROR, 3000));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 为所有 Toast 设置主题
        for (Toast toast : toasts) {
            toast.theme(colors);
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("Toast 气泡通知组件演示", innerW));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 类型说明
        sb.append(colors.mutedFgAnsi()).append("Toast Types:").append(AnsiEscapes.RESET).append("\n\n");

        // 渲染当前选中的 Toast（居中展示）
        Toast current = toasts.get(selectedIndex);
        String rendered = current.render();
        for (String line : rendered.split("\n")) {
            sb.append(AnsiUtils.centerText(line, innerW));
            sb.append("\n");
        }
        sb.append("\n");

        // 显示所有类型指示器
        for (int i = 0; i < toasts.size(); i++) {
            Toast t = toasts.get(i);
            String label = (i + 1) + "." + t.getType().name();
            if (i == selectedIndex) {
                sb.append(colors.highlightBgAnsi()).append(colors.highlightFgAnsi());
                sb.append(" ").append(label).append(" ");
                sb.append(AnsiEscapes.RESET);
            } else {
                sb.append(switch (t.getType()) {
                    case SUCCESS -> colors.goodFgAnsi();
                    case INFO -> colors.infoFgAnsi();
                    case WARNING -> colors.warningFgAnsi();
                    case ERROR -> colors.errorFgAnsi();
                });
                sb.append(" ").append(label).append(" ");
                sb.append(AnsiEscapes.RESET);
            }
            sb.append("  ");
        }
        sb.append("\n\n");

        // 提示信息
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("[1-4] 切换类型  [j/k] 上下选择", innerW));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == KeyResolver.KEY_DOWN) {
            selectedIndex = (selectedIndex + 1) % toasts.size();
        } else if (key == 'k' || key == KeyResolver.KEY_UP) {
            selectedIndex = (selectedIndex - 1 + toasts.size()) % toasts.size();
        } else if (key >= '1' && key <= '4') {
            selectedIndex = key - '1';
        }
    }

    @Override
    public void reset() {
        selectedIndex = 0;
    }
}
