package com.cli.tui.event;

/**
 * 组件级事件基类
 * 用于组件内部状态变更通知
 */
public sealed interface ComponentEvent
    permits SelectionChangedEvent, ActionEvent, FocusChangedEvent {

    /** 事件源组件名称 */
    String source();
}
