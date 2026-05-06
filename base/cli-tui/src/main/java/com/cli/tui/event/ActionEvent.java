package com.cli.tui.event;

/**
 * 动作事件 — 按钮点击、菜单确认等用户动作触发
 */
public record ActionEvent(
    String source,
    String actionName,
    Object data
) implements ComponentEvent {

    public ActionEvent(String source, String actionName) {
        this(source, actionName, null);
    }
}
