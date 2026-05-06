package com.cli.example.feature;

import com.cli.tui.component.BadgeComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 徽章功能 - 组合 BadgeComponent 组件
 */
public class BadgeFeature extends FeatureAdapter {

    private int selectedBadge = 0;
    private final List<BadgeComponent> badges = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();

    public BadgeFeature() {
        super("Badge", "徽章组件 - 状态标签展示");

        // 创建徽章组件
        badges.add(new BadgeComponent().setText("SUCCESS").setStyle(BadgeComponent.Style.SUCCESS));
        badges.add(new BadgeComponent().setText("WARNING").setStyle(BadgeComponent.Style.WARNING));
        badges.add(new BadgeComponent().setText("ERROR").setStyle(BadgeComponent.Style.ERROR));
        badges.add(new BadgeComponent().setText("INFO").setStyle(BadgeComponent.Style.INFO));
        badges.add(new BadgeComponent().setText("NEW").setStyle(BadgeComponent.Style.ACCENT));
        badges.add(new BadgeComponent().setText("HOT").setStyle(BadgeComponent.Style.ERROR));
        badges.add(new BadgeComponent().setText("SALE").setStyle(BadgeComponent.Style.SUCCESS));
        badges.add(new BadgeComponent().setText("FREE").setStyle(BadgeComponent.Style.INFO));

        labels.add("SUCCESS");
        labels.add("WARNING");
        labels.add("ERROR");
        labels.add("INFO");
        labels.add("NEW");
        labels.add("HOT");
        labels.add("SALE");
        labels.add("FREE");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题
        for (BadgeComponent badge : badges) {
            badge.theme(colors);
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("BadgeComponent 徽章组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 徽章展示
        sb.append(colors.mutedFgAnsi()).append("Basic Badges:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 渲染前四个徽章
        sb.append("  ");
        for (int i = 0; i < 4; i++) {
            sb.append(badges.get(i).render()).append("  ");
        }
        sb.append("\n\n");

        // 渲染后四个徽章
        sb.append("  ");
        for (int i = 4; i < 8; i++) {
            sb.append(badges.get(i).render()).append("  ");
        }
        sb.append("\n\n");

        // 选中徽章预览
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi()).append("Selected: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(badges.get(selectedBadge).render());
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 切换  [Home/End] 首/末", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedBadge = (selectedBadge + 1) % badges.size();
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedBadge = (selectedBadge - 1 + badges.size()) % badges.size();
        } else if (key == com.cli.tui.input.KeyResolver.KEY_HOME) {
            selectedBadge = 0;
        } else if (key == com.cli.tui.input.KeyResolver.KEY_END) {
            selectedBadge = badges.size() - 1;
        }
    }

    @Override
    public void reset() {
        selectedBadge = 0;
    }
}