package com.cli.tui.component;

/**
 * TUI 组件接口
 */
public interface Component {

    /**
     * 渲染组件
     */
    String render();

    /**
     * 处理键盘事件
     * @return true 如果事件被处理，false 传递给父组件
     */
    boolean handleKey(int key);

    /**
     * 获取组件宽度
     */
    int getWidth();

    /**
     * 获取组件高度
     */
    int getHeight();

    /**
     * 获取组件位置
     */
    Position getPosition();

    /**
     * 设置组件位置
     */
    void setPosition(int x, int y);

    /**
     * 是否获取焦点
     */
    boolean isFocused();

    /**
     * 设置焦点
     */
    void setFocused(boolean focused);

    /**
     * 获取组件名称
     */
    String getName();

    /**
     * 位置记录
     */
    record Position(int x, int y) {}
}
