package com.cli.tui.layout;

import com.cli.tui.component.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 边框布局 — 五个区域：NORTH/SOUTH/EAST/WEST/CENTER
 * 类似 Java AWT BorderLayout
 */
public class BorderLayout implements Layout {

    /** 区域位置 */
    public enum Region {
        NORTH, SOUTH, EAST, WEST, CENTER
    }

    private final Map<Region, Component> regionComponents = new LinkedHashMap<>();
    private final List<Component> allComponents = new ArrayList<>();
    private int totalWidth = 80;
    private int totalHeight = 24;
    private final int hGap;
    private final int vGap;

    public BorderLayout(int hGap, int vGap) {
        this.hGap = hGap;
        this.vGap = vGap;
    }

    public BorderLayout() {
        this(1, 0);
    }

    /** 设置可用总尺寸 */
    public void setTotalSize(int width, int height) {
        this.totalWidth = width;
        this.totalHeight = height;
    }

    /** 添加组件到指定区域 */
    public void add(Component component, Region region) {
        regionComponents.put(region, component);
        if (!allComponents.contains(component)) {
            allComponents.add(component);
        }
    }

    @Override
    public void add(Component component) {
        add(component, Region.CENTER);
    }

    @Override
    public void add(Component component, Object constraints) {
        if (constraints instanceof Region region) {
            add(component, region);
        } else {
            add(component);
        }
    }

    @Override
    public void remove(Component component) {
        regionComponents.values().remove(component);
        allComponents.remove(component);
    }

    @Override
    public List<Component> getComponents() {
        return List.copyOf(allComponents);
    }

    @Override
    public void layout() {
        // 计算各区域占用
        int northHeight = getHeight(Region.NORTH);
        int southHeight = getHeight(Region.SOUTH);
        int westWidth = getWidth(Region.WEST);
        int eastWidth = getWidth(Region.EAST);

        int centerY = northHeight > 0 ? northHeight + vGap : 0;
        int centerHeight = totalHeight - centerY - (southHeight > 0 ? southHeight + vGap : 0);
        int centerX = westWidth > 0 ? westWidth + hGap : 0;
        int centerWidth = totalWidth - centerX - (eastWidth > 0 ? eastWidth + hGap : 0);

        // NORTH
        Component north = regionComponents.get(Region.NORTH);
        if (north != null) {
            north.setPosition(0, 0);
            resizeIfNeeded(north, totalWidth, northHeight);
        }

        // SOUTH
        Component south = regionComponents.get(Region.SOUTH);
        if (south != null) {
            south.setPosition(0, totalHeight - southHeight);
            resizeIfNeeded(south, totalWidth, southHeight);
        }

        // WEST
        Component west = regionComponents.get(Region.WEST);
        if (west != null) {
            west.setPosition(0, centerY);
            resizeIfNeeded(west, westWidth, centerHeight);
        }

        // EAST
        Component east = regionComponents.get(Region.EAST);
        if (east != null) {
            east.setPosition(totalWidth - eastWidth, centerY);
            resizeIfNeeded(east, eastWidth, centerHeight);
        }

        // CENTER
        Component center = regionComponents.get(Region.CENTER);
        if (center != null) {
            center.setPosition(centerX, centerY);
            resizeIfNeeded(center, centerWidth, centerHeight);
        }
    }

    private int getHeight(Region region) {
        Component comp = regionComponents.get(region);
        return comp != null ? comp.getHeight() : 0;
    }

    private int getWidth(Region region) {
        Component comp = regionComponents.get(region);
        return comp != null ? comp.getWidth() : 0;
    }

    private void resizeIfNeeded(Component comp, int w, int h) {
        if (comp instanceof com.cli.tui.component.BaseComponent bc) {
            bc.resize(w, h);
        }
    }

    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        for (Region region : Region.values()) {
            Component comp = regionComponents.get(region);
            if (comp != null) {
                sb.append(comp.render());
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
