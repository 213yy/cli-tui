package com.cli.example.feature;

import com.cli.tui.component.StatusIndicator;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 状态指示器功能 - StatusIndicator 组件演示
 */
public class StatusIndicatorFeature extends FeatureAdapter {

    private final List<StatusIndicator> indicators = new ArrayList<>();
    private int selectedIndex = 0;

    public StatusIndicatorFeature() {
        super("StatusIndicator", "状态指示器 - 在线/离线/忙碌/警告状态灯");

        indicators.add(new StatusIndicator().status(StatusIndicator.Status.ONLINE).label("在线"));
        indicators.add(new StatusIndicator().status(StatusIndicator.Status.OFFLINE).label("离线"));
        indicators.add(new StatusIndicator().status(StatusIndicator.Status.BUSY).label("忙碌"));
        indicators.add(new StatusIndicator().status(StatusIndicator.Status.WARNING).label("警告"));
        indicators.add(new StatusIndicator().status(StatusIndicator.Status.ERROR).label("错误"));
        indicators.add(new StatusIndicator().status(StatusIndicator.Status.INFO).label("信息"));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        for (StatusIndicator ind : indicators) {
            ind.theme(colors);
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("StatusIndicator 状态指示器演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("↑↓: 切换选中  Enter: 切换状态", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        for (int i = 0; i < indicators.size(); i++) {
            if (i == selectedIndex) {
                sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
            }
            sb.append("  ").append(indicators.get(i).render());
            sb.append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append("\n");
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedIndex = (selectedIndex + 1) % indicators.size();
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedIndex = (selectedIndex - 1 + indicators.size()) % indicators.size();
        } else if (key == '\n' || key == '\r' || key == ' ') {
            StatusIndicator.Status[] statuses = StatusIndicator.Status.values();
            StatusIndicator current = indicators.get(selectedIndex);
            int next = (current.getStatus().ordinal() + 1) % statuses.length;
            current.status(statuses[next]);
        }
    }
}
