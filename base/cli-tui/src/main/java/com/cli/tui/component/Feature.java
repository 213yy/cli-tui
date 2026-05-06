package com.cli.tui.component;

import com.cli.tui.theme.ThemeColors;

/**
 * 功能项接口 - 定义 TUI 功能组件的通用接口
 */
public interface Feature {
    /** 功能名称 */
    String name();

    /** 功能描述 */
    String description();

    /** 渲染功能内容 */
    String render(int width, int height, ThemeColors colors);

    /** 处理按键 */
    void handleKey(int key);

    /** 是否正在交互（如弹出菜单、对话框等） */
    default boolean isInteracting() {
        return false;
    }

    /** 重置功能状态 */
    void reset();

    /** 获取快捷键提示 */
    default String getKeyHint() {
        return null;
    }
}
