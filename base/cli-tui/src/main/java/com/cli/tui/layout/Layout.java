package com.cli.tui.layout;

import com.cli.tui.component.Component;

import java.util.List;

/**
 * 布局接口
 */
public interface Layout {

    /**
     * 添加组件
     */
    void add(Component component);

    /**
     * 添加组件带约束
     */
    void add(Component component, Object constraints);

    /**
     * 移除组件
     */
    void remove(Component component);

    /**
     * 获取所有组件
     */
    List<Component> getComponents();

    /**
     * 计算布局
     */
    void layout();

    /**
     * 渲染布局
     */
    String render();
}
