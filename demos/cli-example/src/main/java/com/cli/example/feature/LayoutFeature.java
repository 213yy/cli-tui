package com.cli.example.feature;

import com.cli.tui.component.Button;
import com.cli.tui.component.Label;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.layout.VBox;
import com.cli.tui.layout.HBox;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 布局功能 - V/H 快捷键切换垂直/水平布局
 */
public class LayoutFeature extends FeatureAdapter {

    private final Label label1, label2;
    private final Button btn1;
    private final VBox vBox;
    private final HBox hBox;
    private int layoutMode = 0;
    private boolean showBorder = true;

    public LayoutFeature() {
        super("Layout", "布局组件 - VBox/HBox");

        // 创建 3 个组件用于演示布局
        label1 = new Label("Label-1");
        label2 = new Label("Label-2");
        btn1 = new Button("Button-1");

        // VBox: 垂直排列
        vBox = new VBox(1);
        vBox.add(label1);
        vBox.add(label2);
        vBox.add(btn1);

        // HBox: 水平排列
        hBox = new HBox(1);
        hBox.add(label1);
        hBox.add(label2);
        hBox.add(btn1);
    }

    /** 用边框字符包装组件内容 */
    private String wrapWithBorder(String content, ThemeColors colors, boolean showBorder, int maxWidth) {
        if (!showBorder) {
            return content;
        }
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;
        int innerW = maxWidth - 2;

        sb.append(border).append("+").append("-".repeat(innerW)).append("+").append(reset).append("\n");
        for (String line : content.split("\n")) {
            sb.append(border).append("|").append(reset);
            int lineW = AnsiUtils.displayWidth(line);
            sb.append(line);
            if (lineW < innerW) {
                sb.append(" ".repeat(innerW - lineW));
            }
            sb.append(border).append("|").append(reset).append("\n");
        }
        sb.append(border).append("+").append("-".repeat(innerW)).append("+").append(reset);
        return sb.toString();
    }

    /** 渲染带边框的组件列表 */
    private String renderBorderedComponents(ThemeColors colors, int width) {
        StringBuilder sb = new StringBuilder();
        int contentW = width - 4;

        label1.theme(colors);
        label2.theme(colors);
        btn1.theme(colors);

        if (layoutMode == 0) {
            // VBox: 每个组件单独一行
            for (int i = 0; i < 3; i++) {
                String comp = switch (i) {
                    case 0 -> label1.render();
                    case 1 -> label2.render();
                    default -> btn1.render();
                };
                String bordered = wrapWithBorder(comp, colors, showBorder, 20);
                sb.append(bordered);
                if (i < 2) sb.append("\n");
            }
        } else {
            // HBox: 所有组件在一行
            String l1 = label1.render();
            String l2 = label2.render();
            String b1 = btn1.render();
            String combined = l1 + " " + l2 + " " + b1;
            String bordered = wrapWithBorder(combined, colors, showBorder, 40);
            sb.append(bordered);
        }
        return sb.toString();
    }

    @Override
    public String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("LayoutComponent 布局组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 当前布局
        String layoutName = layoutMode == 0 ? "VBox (垂直排列)" : "HBox (水平排列)";
        sb.append(colors.accentFgAnsi()).append(">> ").append(AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前: ").append(AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(layoutName).append(AnsiEscapes.RESET);
        sb.append("\n\n");

        // 直接渲染带边框的组件内容
        sb.append(renderBorderedComponents(colors, width));

        sb.append("\n\n");

        // 说明
        sb.append(colors.mutedFgAnsi());
        sb.append("VBox: 垂直排列组件 (上下堆叠)\n");
        sb.append("HBox: 水平排列组件 (左右并排)\n\n");
        sb.append(AnsiUtils.centerText("[V] VBox  [H] HBox  [B] 边框  [R] 重置", width)).append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        char c = Character.toLowerCase((char) key);
        if (c == 'v') {
            layoutMode = 0;
        } else if (c == 'h') {
            layoutMode = 1;
        } else if (c == 'b') {
            showBorder = !showBorder;
        } else if (c == 'r') {
            reset();
        }
    }

    @Override
    public void reset() {
        layoutMode = 0;
        showBorder = true;
    }
}
