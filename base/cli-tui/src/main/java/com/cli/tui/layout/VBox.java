package com.cli.tui.layout;

import com.cli.tui.component.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 垂直布局 — 支持权重分配和对齐
 */
public class VBox implements Layout {

    private final List<ComponentEntry> components = new ArrayList<>();
    private final int spacing;
    private int totalHeight = 0;

    public VBox() {
        this(0);
    }

    public VBox(int spacing) {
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

        // 计算固定高度总和和权重总和
        int fixedHeight = 0;
        int totalWeight = 0;
        for (ComponentEntry entry : components) {
            if (entry.constraint.weight() > 0) {
                totalWeight += entry.constraint.weight();
            } else {
                fixedHeight += Math.max(entry.component.getHeight(), entry.constraint.minHeight());
            }
        }
        fixedHeight += spacing * (components.size() - 1);

        // 可分配的弹性空间
        int flexSpace = Math.max(0, totalHeight - fixedHeight);

        int y = 0;
        for (ComponentEntry entry : components) {
            int h;
            if (entry.constraint.weight() > 0 && totalWeight > 0) {
                h = (int) ((long) flexSpace * entry.constraint.weight() / totalWeight);
            } else {
                h = Math.max(entry.component.getHeight(), entry.constraint.minHeight());
            }
            h = Math.max(h, entry.constraint.minHeight());

            entry.component.setPosition(0, y);
            if (entry.component instanceof com.cli.tui.component.BaseComponent bc) {
                bc.resize(Math.max(entry.component.getWidth(), entry.constraint.minWidth()), h);
            }
            y += h + spacing;
        }
    }

    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < components.size(); i++) {
            sb.append(components.get(i).component.render());
            if (i < components.size() - 1) {
                sb.append("\n".repeat(1 + spacing));
            }
        }
        return sb.toString();
    }

    /** 设置布局总高度（弹性分配依赖此值） */
    public void setTotalHeight(int height) {
        this.totalHeight = height;
    }

    private record ComponentEntry(Component component, LayoutConstraint constraint) {}
}
