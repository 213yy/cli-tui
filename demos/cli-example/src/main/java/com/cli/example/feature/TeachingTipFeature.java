package com.cli.example.feature;

import com.cli.tui.component.TeachingTip;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 教学提示功能 - TeachingTip 组件演示
 */
public class TeachingTipFeature extends FeatureAdapter {

    private final TeachingTip tip;
    private boolean showTip = false;

    public TeachingTipFeature() {
        super("TeachingTip", "教学提示 - 首次使用的箭头指引");
        this.tip = new TeachingTip(45, 6);
        tip.title("新功能提示")
           .content("您可以使用快捷键快速切换主题。\n按 T 键试一试！")
           .placement(TeachingTip.Placement.BOTTOM)
           .visible(false);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        tip.theme(colors);
        tip.resize(Math.min(45, Math.max(30, width - 4)), Math.min(6, height - 4));

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TeachingTip 教学提示演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Enter: 显示提示  ESC/任意键: 关闭", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        if (showTip) {
            sb.append(tip.render()).append("\n");
        } else {
            sb.append(colors.fgAnsi()).append("按 Enter 显示教学提示...").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (showTip) {
            tip.handleKey(key);
            showTip = false;
        } else {
            if (key == '\n' || key == '\r' || key == ' ') {
                showTip = true;
                tip.visible(true);
            }
        }
    }

    @Override
    public void reset() {
        showTip = false;
        tip.visible(false);
    }
}
