package com.cli.tui.event;

/**
 * 选择变更事件 — 列表、菜单等选择项变化时触发
 */
public record SelectionChangedEvent(
    String source,
    int oldIndex,
    int newIndex,
    Object selectedItem
) implements ComponentEvent {}
