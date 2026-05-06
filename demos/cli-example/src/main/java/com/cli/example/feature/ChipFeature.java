package com.cli.example.feature;

import com.cli.tui.component.ChipComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 芯片功能 - 组合 ChipComponent 组件
 */
public class ChipFeature extends FeatureAdapter {

    private final ChipComponent chips;

    public ChipFeature() {
        super("Chip", "芯片 - 可选择的标签组");
        this.chips = new ChipComponent();
        chips.setChips(java.util.Arrays.asList("Angular", "React", "Vue", "Svelte", "Next.js"));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        chips.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ChipComponent 芯片组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 芯片
        sb.append("  ").append(chips.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        chips.handleKey(key);
    }

    @Override
    public void reset() {
        chips.setChips(java.util.Arrays.asList("Angular", "React", "Vue", "Svelte", "Next.js"));
    }
}