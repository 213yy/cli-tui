package com.cli.tui.layout;

import com.cli.tui.component.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 水平布局 — 支持权重分配和垂直对齐
 */
public class HBox implements Layout {

    private final List<ComponentEntry> components = new ArrayList<>();
    private final int spacing;
    private int totalWidth = 0;
    private int totalHeight = 0;

    public HBox() {
        this(0);
    }

    public HBox(int spacing) {
        this.spacing = spacing;
    }

    @Override
    public void add(Component component) {
        components.add(new ComponentEntry(component, LayoutConstraint.DEFAULT));
    }

    @Override
    public void add(Component component, Object constraints) {
        LayoutConstraint c = constraints instanceof LayoutConstraint lc ? lc : LayoutConstraint.DEFAULT;
        components.add(new ComponentEntry(component, c));
    }

    @Override
    public void remove(Component component) {
        components.removeIf(e -> e.component == component);
    }

    @Override
    public List<Component> getComponents() {
        return components.stream().map(e -> e.component).toList();
    }

    @Override
    public void layout() {
        if (components.isEmpty()) return;

        // 计算固定宽度总和和权重总和
        int fixedWidth = 0;
        int totalWeight = 0;
        for (ComponentEntry entry : components) {
            if (entry.constraint.weight() > 0) {
                totalWeight += entry.constraint.weight();
            } else {
                fixedWidth += Math.max(entry.component.getWidth(), entry.constraint.minWidth());
            }
        }
        fixedWidth += spacing * (components.size() - 1);

        int flexSpace = Math.max(0, totalWidth - fixedWidth);

        int x = 0;
        for (ComponentEntry entry : components) {
            int w;
            if (entry.constraint.weight() > 0 && totalWeight > 0) {
                w = (int) ((long) flexSpace * entry.constraint.weight() / totalWeight);
            } else {
                w = Math.max(entry.component.getWidth(), entry.constraint.minWidth());
            }
            w = Math.max(w, entry.constraint.minWidth());

            // 垂直对齐
            int compH = entry.component.getHeight();
            int y = switch (entry.constraint.alignment()) {
                case END -> totalHeight - compH;
                case CENTER -> (totalHeight - compH) / 2;
                case FILL -> 0;
                default -> 0;
            };

            entry.component.setPosition(x, y);
            if (entry.constraint.alignment() == LayoutConstraint.Alignment.FILL
                && entry.component instanceof com.cli.tui.component.BaseComponent bc) {
                bc.resize(w, totalHeight);
            }
            x += w + spacing;
        }
    }

    @Override
    public String render() {
        // 需要多行合并渲染（处理不同高度的组件）
        if (components.isEmpty()) return "";

        // 收集每个组件的渲染行
        List<String[]> componentLines = new ArrayList<>();
        int maxLines = 0;
        for (ComponentEntry entry : components) {
            String[] lines = entry.component.render().split("\n", -1);
            componentLines.add(lines);
            maxLines = Math.max(maxLines, lines.length);
        }

        // 逐行合并
        StringBuilder sb = new StringBuilder();
        for (int line = 0; line < maxLines; line++) {
            for (int i = 0; i < componentLines.size(); i++) {
                String[] lines = componentLines.get(i);
                if (line < lines.length) {
                    sb.append(lines[line]);
                }
                // 补齐宽度
                if (i < componentLines.size() - 1) {
                    sb.append(" ".repeat(spacing));
                }
            }
            if (line < maxLines - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    /** 设置布局总宽度和高度 */
    public void setTotalSize(int width, int height) {
        this.totalWidth = width;
        this.totalHeight = height;
    }

    public int getWidth() {
        return components.stream().mapToInt(e -> e.component().getWidth()).sum()
            + spacing * Math.max(0, components.size() - 1);
    }

    public int getHeight() {
        return components.stream().mapToInt(e -> e.component().getHeight()).max().orElse(0);
    }

    private record ComponentEntry(Component component, LayoutConstraint constraint) {}
}
