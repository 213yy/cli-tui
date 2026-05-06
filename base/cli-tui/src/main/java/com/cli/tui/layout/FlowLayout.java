package com.cli.tui.layout;

import com.cli.tui.component.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 流式布局 — 组件按行排列，超出宽度自动换行
 * 类似 CSS flex-wrap
 */
public class FlowLayout implements Layout {

    private final int hGap;
    private final int vGap;
    private final List<Component> components = new ArrayList<>();
    private int totalWidth = 80;

    public FlowLayout(int hGap, int vGap) {
        this.hGap = hGap;
        this.vGap = vGap;
    }

    public FlowLayout() {
        this(1, 0);
    }

    /** 设置可用总宽度 */
    public void setTotalWidth(int width) {
        this.totalWidth = width;
    }

    @Override
    public void add(Component component) {
        components.add(component);
    }

    @Override
    public void add(Component component, Object constraints) {
        add(component);
    }

    @Override
    public void remove(Component component) {
        components.remove(component);
    }

    @Override
    public List<Component> getComponents() {
        return List.copyOf(components);
    }

    @Override
    public void layout() {
        int curX = 0;
        int curY = 0;
        int rowHeight = 0;

        for (Component comp : components) {
            int compWidth = comp.getWidth();
            int compHeight = comp.getHeight();

            // 换行判断
            if (curX > 0 && curX + compWidth > totalWidth) {
                curX = 0;
                curY += rowHeight + vGap;
                rowHeight = 0;
            }

            comp.setPosition(curX, curY);
            curX += compWidth + hGap;
            rowHeight = Math.max(rowHeight, compHeight);
        }
    }

    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < components.size(); i++) {
            sb.append(components.get(i).render());
            if (i < components.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
