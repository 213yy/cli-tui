package com.cli.tui.component.adapter;

import com.cli.tui.component.BaseComponent;
import com.cli.tui.component.Component;
import com.cli.tui.component.Feature;
import com.cli.tui.theme.ThemeColors;

/**
 * Feature 适配器基类 - 模板方法模式
 *
 * 定义 Feature 渲染骨架，子类实现具体渲染逻辑
 */
public abstract class FeatureAdapter implements Feature {

    protected Component component;
    protected String name;
    protected String description;

    public FeatureAdapter(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // ========== 模板方法 ==========

    /**
     * 模板方法 - 定义渲染骨架
     */
    @Override
    public final String render(int width, int height, ThemeColors colors) {
        beforeRender(width, height, colors);
        String content = doRender(width, height, colors);
        afterRender();
        return content;
    }

    // ========== 钩子方法 ==========

    /**
     * 渲染前准备 - 钩子方法
     */
    protected void beforeRender(int width, int height, ThemeColors colors) {
        if (component instanceof BaseComponent bc) {
            bc.resize(width, height);
            bc.setTheme(colors);
        }
    }

    /**
     * 渲染后清理 - 钩子方法
     */
    protected void afterRender() {
        // 默认空实现
    }

    /**
     * 具体渲染逻辑 - 子类实现
     */
    protected abstract String doRender(int width, int height, ThemeColors colors);

    // ========== 接口方法实现 ==========

    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public void handleKey(int key) {
        if (component != null) {
            component.handleKey(key);
        }
    }

    @Override
    public void reset() {
        // 子类可覆盖
    }

    @Override
    public String getKeyHint() {
        return null;
    }
}