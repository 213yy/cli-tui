package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 树形组件 - 用于显示层次结构数据
 */
public class TreeComponent extends BaseComponent {

    private String title = "";
    private String iconStyle = AnsiEscapes.fg256(255, 140, 66);
    private final List<TreeNode> nodes = new ArrayList<>();
    private int selectedIndex = 0;

    public TreeComponent(int width, int height) {
        super(null, width, height);
    }

    public TreeComponent title(String title) {
        this.title = title;
        return this;
    }

    public TreeComponent iconStyle(String style) {
        this.iconStyle = style;
        return this;
    }

    public TreeComponent addNode(String label, boolean expanded) {
        nodes.add(new TreeNode(label, expanded));
                markDirty();
        return this;
    }

    /** 链式调用设置主题 */
    public TreeComponent theme(ThemeColors colors) {
        setTheme(colors);
                markDirty();
        return this;
    }

    /** 获取选中节点的标签 */
    public String getSelectedNodeLabel() {
        if (selectedIndex >= 0 && selectedIndex < nodes.size()) {
            String label = nodes.get(selectedIndex).label;
            // 去掉前导缩进
            return label.stripLeading();
        }
        return null;
    }

    /** 获取选中索引 */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /** 清除所有节点 */
    public void clear() {
        nodes.clear();
        selectedIndex = 0;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        // 使用主题色
        String borderC = themeColors != null ? themeColors.borderFgAnsi() : "";
        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.REVERSE;
        String highlightFg = themeColors != null ? themeColors.highlightFgAnsi() : "";
        String mutedC = themeColors != null ? themeColors.mutedFgAnsi() : "";

        // 标题栏
        renderTitleBar(borderC);

        // 节点列表
        for (int i = 0; i < nodes.size(); i++) {
            TreeNode node = nodes.get(i);
            boolean isSelected = (i == selectedIndex);

            String prefix = node.expanded ? "▼" : "▶";

            // 缩进计算
            int indent = 0;
            if (node.label.startsWith("  |")) {
                indent = 4;
            } else if (node.label.startsWith("  +")) {
                indent = 4;
            } else if (node.label.startsWith("    ")) {
                indent = 6;
            }

            if (isSelected) {
                // 选中行：高亮背景 + > 光标
                output.append(highlightBg).append(highlightFg);
                output.append(">").append(AnsiEscapes.RESET).append(" ");
                output.append(highlightBg).append(highlightFg);
                output.append(" ".repeat(Math.max(0, indent - 1)));
                output.append(prefix).append(AnsiEscapes.RESET).append(" ");
                output.append(highlightBg).append(highlightFg);
                output.append(node.label).append(AnsiEscapes.RESET);
            } else {
                // 非选中行
                output.append(" ".repeat(indent));
                output.append(mutedC).append(prefix).append(AnsiEscapes.RESET).append(" ");
                output.append(node.label);
            }

            output.append("\n");
        }

        return output.toString();
    }

    private void renderTitleBar(String borderC) {
        if (title.isEmpty()) return;

        String hl = borderC.isEmpty() ? String.valueOf(borderChars.horizontal()) : borderC + borderChars.horizontal() + AnsiEscapes.RESET;
        String tl = borderC.isEmpty() ? String.valueOf(borderChars.topLeft()) : borderC + borderChars.topLeft() + AnsiEscapes.RESET;
        String tr = borderC.isEmpty() ? String.valueOf(borderChars.topRight()) : borderC + borderChars.topRight() + AnsiEscapes.RESET;
        String vl = borderC.isEmpty() ? String.valueOf(borderChars.vertical()) : borderC + borderChars.vertical() + AnsiEscapes.RESET;
        String ml = borderC.isEmpty() ? String.valueOf(borderChars.tRight()) : borderC + borderChars.tRight() + AnsiEscapes.RESET;
        String mr = borderC.isEmpty() ? String.valueOf(borderChars.tLeft()) : borderC + borderChars.tLeft() + AnsiEscapes.RESET;

        output.append(tl);
        for (int i = 0; i < width - 2; i++) output.append(hl);
        output.append(tr).append("\n");

        String titleText = " " + title + " ";
        output.append(vl).append(titleText);

        int padding = width - 2 - titleText.length();
        for (int i = 0; i < padding; i++) output.append(" ");
        output.append(vl).append("\n");

        output.append(ml);
        for (int i = 0; i < width - 2; i++) output.append(hl);
        output.append(mr).append(AnsiEscapes.RESET).append("\n");
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                if (selectedIndex > 0) selectedIndex--; markDirty();yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                if (selectedIndex < nodes.size() - 1) selectedIndex++; markDirty();yield true;
            }
            case ' ', '\n', '\r' -> {
                if (selectedIndex < nodes.size()) {
                    nodes.get(selectedIndex).expanded = !nodes.get(selectedIndex).expanded;
                }
                yield true;
            }
            default -> false;
        };
    }

    private static class TreeNode {
        String label;
        boolean expanded;

        TreeNode(String label, boolean expanded) {
            this.label = label;
            this.expanded = expanded;
        }
    }
}
