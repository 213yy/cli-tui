package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 分隔线组件 - 支持水平/垂直方向、居中标签、自适应边框风格
 */
public class SeparatorComponent extends BaseComponent {

    public enum Direction {
        HORIZONTAL, VERTICAL
    }

    private Direction direction = Direction.HORIZONTAL;
    private String label = "";
    private ThemeColors themeColors;

    public SeparatorComponent() {
        super("Separator", 40, 1);
    }

    public SeparatorComponent(int width) {
        super("Separator", width, 1);
    }

    public SeparatorComponent direction(Direction direction) {
        this.direction = direction;
        return this;
    }

    public SeparatorComponent label(String label) {
        this.label = label;
        return this;
    }

    public SeparatorComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String color = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);

        if (direction == Direction.VERTICAL) {
            // 垂直分隔线
            String vStr = String.valueOf(borderChars.vertical());
            for (int i = 0; i < height; i++) {
                output.append(color).append(vStr).append(AnsiEscapes.RESET);
                if (i < height - 1) output.append("\n");
            }
            return output.toString();
        }

        // 水平分隔线
        if (label.isEmpty()) {
            output.append(color).append(borderChars.hLine(width)).append(AnsiEscapes.RESET);
            return output.toString();
        }

        // 带标签的分隔线：─── 标签 ───
        int labelW = AnsiUtils.displayWidth(label);
        int totalPad = Math.max(0, width - labelW);
        int leftPad = totalPad / 2;
        int rightPad = totalPad - leftPad;

        // 标签两侧至少留 2 个字符的线
        if (leftPad < 2 || rightPad < 2) {
            // 空间不足，直接显示标签
            output.append(accent).append(AnsiEscapes.BOLD).append(label).append(AnsiEscapes.RESET);
            return output.toString();
        }

        output.append(color).append(borderChars.hLine(leftPad - 1)).append(AnsiEscapes.RESET);
        output.append(" ").append(accent).append(AnsiEscapes.BOLD).append(label).append(AnsiEscapes.RESET).append(" ");
        output.append(color).append(borderChars.hLine(rightPad - 1)).append(AnsiEscapes.RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
