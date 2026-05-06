package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 教学提示组件 - 首次使用时的箭头指引
 *
 * 特性：
 * - 带箭头指向的提示气泡
 * - 支持上/下/左/右四个方向
 * - 支持标题和内容
 * - 可关闭（按 ESC 或任意键）
 */
public class TeachingTip extends BaseComponent {

    public enum Placement {
        TOP, BOTTOM, LEFT, RIGHT
    }

    private String title = "";
    private String content = "";
    private Placement placement = Placement.BOTTOM;
    private boolean visible = false;
    private ThemeColors themeColors;

    public TeachingTip(int width, int height) {
        super("TeachingTip", width, height);
    }

    public TeachingTip title(String title) {
        this.title = title;
        return this;
    }

    public TeachingTip content(String content) {
        this.content = content;
        return this;
    }

    public TeachingTip placement(Placement placement) {
        this.placement = placement;
        return this;
    }

    public TeachingTip visible(boolean visible) {
        this.visible = visible;
        return this;
    }

    public boolean isVisible() {
        return visible;
    }

    public TeachingTip theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        if (!visible) return "";

        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String reset = AnsiEscapes.RESET;
        int innerW = width - 2;

        // 箭头行
        String arrow = switch (placement) {
            case TOP -> " ▲ ";
            case BOTTOM -> " ▼ ";
            case LEFT -> "◀";
            case RIGHT -> "▶";
        };
        int arrowW = AnsiUtils.displayWidth(arrow);

        if (placement == Placement.TOP || placement == Placement.BOTTOM) {
            // 水平箭头在中间
            int arrowPad = (innerW - arrowW) / 2;
            if (placement == Placement.BOTTOM) {
                output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset).append("\n");
            } else {
                // 箭头在上
                output.append(" ".repeat(arrowPad + 1)).append(accent).append(arrow).append(reset).append("\n");
            }
        }

        // 标题行
        output.append(borderColor).append(borderChars.vertical()).append(reset);
        output.append(titleColor).append(AnsiEscapes.BOLD).append(" ").append(title).append(reset);
        int titlePad = Math.max(0, innerW - 1 - AnsiUtils.displayWidth(title));
        output.append(" ".repeat(titlePad));
        output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");

        // 内容行
        String[] lines = wrapText(content, innerW - 2);
        for (String line : lines) {
            int lw = AnsiUtils.displayWidth(line);
            int pad = Math.max(0, innerW - 2 - lw);
            output.append(borderColor).append(borderChars.vertical()).append(reset);
            output.append(" ").append(fg).append(line).append(reset);
            output.append(" ".repeat(pad + 1));
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底边框或箭头
        if (placement == Placement.TOP) {
            output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);
        } else if (placement == Placement.BOTTOM) {
            int arrowPad = (innerW - arrowW) / 2;
            output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset).append("\n");
            output.append(" ".repeat(arrowPad + 1)).append(accent).append(arrow).append(reset);
        } else {
            output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (visible) {
            visible = false;
            return true;
        }
        return false;
    }

    private String[] wrapText(String text, int maxWidth) {
        if (text == null || text.isEmpty()) return new String[]{""};
        String[] paragraphs = text.split("\n", -1);
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (String para : paragraphs) {
            while (AnsiUtils.displayWidth(para) > maxWidth) {
                String cut = AnsiUtils.truncateToWidth(para, maxWidth);
                lines.add(cut);
                int cutLen = cut.length();
                para = para.substring(cutLen);
            }
            lines.add(para);
        }
        return lines.toArray(new String[0]);
    }
}
