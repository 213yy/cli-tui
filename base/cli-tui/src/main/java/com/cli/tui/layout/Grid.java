package com.cli.tui.layout;

import com.cli.tui.component.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 网格布局 — 按行列排列组件
 * 支持跨行跨列
 */
public class Grid implements Layout {

    private final int columns;
    private final int cellWidth;
    private final int cellHeight;
    private final int hGap;
    private final int vGap;
    private final List<ComponentEntry> components = new ArrayList<>();

    /**
     * @param columns   列数
     * @param cellWidth 单元格宽度
     * @param cellHeight 单元格高度
     * @param hGap      水平间距
     * @param vGap      垂直间距
     */
    public Grid(int columns, int cellWidth, int cellHeight, int hGap, int vGap) {
        this.columns = columns;
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        this.hGap = hGap;
        this.vGap = vGap;
    }

    public Grid(int columns, int cellWidth, int cellHeight) {
        this(columns, cellWidth, cellHeight, 1, 0);
    }

    @Override
    public void add(Component component) {
        components.add(new ComponentEntry(component, 1, 1));
    }

    @Override
    public void add(Component component, Object constraints) {
        if (constraints instanceof GridConstraint gc) {
            components.add(new ComponentEntry(component, gc.colSpan(), gc.rowSpan()));
        } else {
            add(component);
        }
    }

    /** 添加组件到指定行列 */
    public void add(Component component, int row, int col) {
        components.add(new ComponentEntry(component, row, col, 1, 1));
    }

    /** 添加组件到指定行列，跨多列 */
    public void add(Component component, int row, int col, int colSpan, int rowSpan) {
        components.add(new ComponentEntry(component, row, col, colSpan, rowSpan));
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
        int autoRow = 0;
        int autoCol = 0;
        for (ComponentEntry entry : components) {
            int row = entry.row >= 0 ? entry.row : autoRow;
            int col = entry.col >= 0 ? entry.col : autoCol;

            int x = col * (cellWidth + hGap);
            int y = row * (cellHeight + vGap);
            int w = entry.colSpan * cellWidth + (entry.colSpan - 1) * hGap;
            int h = entry.rowSpan * cellHeight + (entry.rowSpan - 1) * vGap;

            entry.component.setPosition(x, y);
            if (entry.component instanceof com.cli.tui.component.BaseComponent bc) {
                bc.resize(w, h);
            }

            if (entry.col < 0) {
                autoCol += entry.colSpan;
                if (autoCol >= columns) {
                    autoCol = 0;
                    autoRow++;
                }
            }
        }
    }

    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < components.size(); i++) {
            sb.append(components.get(i).component.render());
            if (i < components.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    /** 网格约束 */
    public record GridConstraint(int colSpan, int rowSpan) {
        public static final GridConstraint DEFAULT = new GridConstraint(1, 1);
    }

    private static class ComponentEntry {
        final Component component;
        int row, col;
        final int colSpan, rowSpan;

        ComponentEntry(Component component, int colSpan, int rowSpan) {
            this(component, -1, -1, colSpan, rowSpan);
        }

        ComponentEntry(Component component, int row, int col, int colSpan, int rowSpan) {
            this.component = component;
            this.row = row;
            this.col = col;
            this.colSpan = colSpan;
            this.rowSpan = rowSpan;
        }
    }
}
