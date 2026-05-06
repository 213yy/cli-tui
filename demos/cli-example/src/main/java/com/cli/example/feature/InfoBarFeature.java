package com.cli.example.feature;

import com.cli.tui.component.InfoBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 信息条功能 - InfoBar 组件演示
 */
public class InfoBarFeature extends FeatureAdapter {

    private final List<InfoBar> infoBars = new ArrayList<>();
    private int selectedIndex = 0;

    public InfoBarFeature() {
        super("InfoBar", "信息条 - 轻量非阻断式消息提示");

        infoBars.add(new InfoBar(50)
            .severity(InfoBar.Severity.SUCCESS)
            .title("保存成功")
            .message("您的更改已成功保存到服务器。"));

        infoBars.add(new InfoBar(50)
            .severity(InfoBar.Severity.INFO)
            .title("系统通知")
            .message("系统将在今晚 23:00 进行例行维护，预计耗时 30 分钟。"));

        infoBars.add(new InfoBar(50)
            .severity(InfoBar.Severity.WARNING)
            .title("注意")
            .message("检测到未保存的更改，建议在离开前保存。"));

        infoBars.add(new InfoBar(50)
            .severity(InfoBar.Severity.ERROR)
            .title("连接失败")
            .message("无法连接到远程服务器，请检查网络设置后重试。"));

        infoBars.add(new InfoBar(50)
            .severity(InfoBar.Severity.INFO)
            .title("提示")
            .message("使用 Tab 键可以在不同输入框之间快速切换焦点。")
            .closable(true));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        int barW = Math.min(60, Math.max(30, width - 4));
        for (InfoBar bar : infoBars) {
            bar.theme(colors);
            bar.resize(barW, bar.getHeight());
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("InfoBar 信息条组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("↑↓: 切换  X: 关闭(可关闭的)  R: 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        for (int i = 0; i < infoBars.size(); i++) {
            if (i == selectedIndex) {
                sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
            }
            String rendered = infoBars.get(i).render();
            if (!rendered.isEmpty()) {
                sb.append(rendered);
                sb.append(com.cli.tui.core.AnsiEscapes.RESET);
                sb.append("\n\n");
            } else {
                sb.append(com.cli.tui.core.AnsiEscapes.RESET);
                sb.append(colors.mutedFgAnsi()).append("[已关闭]").append(com.cli.tui.core.AnsiEscapes.RESET);
                sb.append("\n\n");
            }
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedIndex = (selectedIndex + 1) % infoBars.size();
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedIndex = (selectedIndex - 1 + infoBars.size()) % infoBars.size();
        } else if (key == 'x' || key == 'X') {
            infoBars.get(selectedIndex).handleKey(key);
        } else if (key == 'r' || key == 'R') {
            reset();
        }
    }

    @Override
    public void reset() {
        selectedIndex = 0;
        for (InfoBar bar : infoBars) {
            bar.setClosed(false);
        }
    }
}
