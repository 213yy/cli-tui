package com.cli.tui.event;

/**
 * 焦点变更事件 — 组件获得或失去焦点时触发
 */
public record FocusChangedEvent(
    String source,
    boolean focused
) implements ComponentEvent {}
