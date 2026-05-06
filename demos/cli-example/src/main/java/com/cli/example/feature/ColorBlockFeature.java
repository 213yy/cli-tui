package com.cli.example.feature;

import com.cli.tui.component.ColorBlockComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 颜色块功能 - 显示颜色预览
 */
public class ColorBlockFeature extends FeatureAdapter {

    private final ColorBlockComponent[] blocks = new ColorBlockComponent[4];

    public ColorBlockFeature() {
        super("ColorBlock", "颜色块 - 色值预览");
        blocks[0] = new ColorBlockComponent();
        blocks[0].setLabel("Orange").setColor(255, 140, 66);
        blocks[1] = new ColorBlockComponent();
        blocks[1].setLabel("Blue").setColor(66, 165, 245);
        blocks[2] = new ColorBlockComponent();
        blocks[2].setLabel("Green").setColor(76, 175, 80);
        blocks[3] = new ColorBlockComponent();
        blocks[3].setLabel("Purple").setColor(156, 39, 176);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        int blockW = Math.max(16, (width - 10) / 2);
        for (ColorBlockComponent block : blocks) {
            block.theme(colors);
            block.resize(blockW, block.getHeight());
        }

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ColorBlockComponent 颜色块组件演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 颜色块网格（2x2 并排，逐行拼接）
        for (int r = 0; r < 2; r++) {
            int leftIdx = r * 2;
            int rightIdx = leftIdx + 1;
            String[] leftLines = blocks[leftIdx].render().split("\n", -1);
            String[] rightLines = blocks[rightIdx].render().split("\n", -1);
            int maxLines = Math.max(leftLines.length, rightLines.length);
            for (int i = 0; i < maxLines; i++) {
                String left = i < leftLines.length ? leftLines[i] : "";
                String right = i < rightLines.length ? rightLines[i] : "";
                sb.append(left).append("  ").append(right).append("\n");
            }
            sb.append("\n");
        }

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ColorBlock 显示 RGB 颜色值预览", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }
}