package com.cli.tui.test;

import com.cli.tui.component.BaseComponent;
import com.cli.tui.component.Component;
import com.cli.tui.theme.Theme;
import com.cli.tui.theme.ThemeColors;

/**
 * 组件测试工具 — 提供组件渲染、交互测试支持
 */
public class ComponentTester {

    private ThemeColors colors = Theme.DEFAULT.colors();

    /** 设置测试主题 */
    public ComponentTester withTheme(ThemeColors colors) {
        this.colors = colors;
        return this;
    }

    /** 渲染组件并返回结果 */
    public String render(Component component) {
        if (component instanceof BaseComponent bc) {
            bc.setTheme(colors);
        }
        return component.render();
    }

    /** 渲染组件并验证不为空 */
    public String renderAndAssertNotEmpty(Component component) {
        String result = render(component);
        if (result == null || result.isEmpty()) {
            throw new AssertionError("组件渲染结果为空: " + component.getName());
        }
        return result;
    }

    /** 模拟按键事件 */
    public boolean sendKey(Component component, int key) {
        return component.handleKey(key);
    }

    /** 设置组件尺寸 */
    public void resize(BaseComponent component, int width, int height) {
        component.resize(width, height);
    }

    /** 设置组件焦点 */
    public void focus(Component component) {
        component.setFocused(true);
    }

    /** 取消焦点 */
    public void unfocus(Component component) {
        component.setFocused(false);
    }

    /** 断言组件尺寸 */
    public void assertSize(Component component, int expectedWidth, int expectedHeight) {
        if (component.getWidth() != expectedWidth || component.getHeight() != expectedHeight) {
            throw new AssertionError(
                String.format("组件尺寸不匹配: 期望 %dx%d, 实际 %dx%d",
                    expectedWidth, expectedHeight, component.getWidth(), component.getHeight())
            );
        }
    }

    /** 断言渲染结果包含指定文本 */
    public void assertRenderContains(Component component, String expected) {
        String rendered = render(component);
        if (!rendered.contains(expected)) {
            throw new AssertionError(
                "渲染结果不包含 '" + expected + "':\n" + rendered
            );
        }
    }

    /** 断言渲染结果不包含 ANSI 转义序列（纯文本） */
    public void assertRenderIsPlainText(Component component) {
        String rendered = render(component);
        if (rendered.contains("\033[") || rendered.contains("[")) {
            throw new AssertionError("渲染结果包含 ANSI 转义序列");
        }
    }
}
