package com.cli.core.plugin;

/**
 * 插件接口 — 所有 CLI 插件必须实现此接口
 * 通过 ServiceLoader 自动发现
 *
 * 使用方式：
 * 1. 实现此接口
 * 2. 在 META-INF/services/com.cli.core.plugin.Plugin 中注册
 * 3. PluginManager 自动加载
 */
public interface Plugin {

    /** 插件唯一标识 */
    String id();

    /** 插件显示名称 */
    String name();

    /** 插件版本 */
    default String version() {
        return "1.0.0";
    }

    /** 插件描述 */
    default String description() {
        return "";
    }

    /** 插件初始化（应用启动时调用） */
    default void onInit(PluginContext context) {}

    /** 插件销毁（应用关闭时调用） */
    default void onDestroy() {}

    /** 插件优先级（越小越先加载，默认 100） */
    default int priority() {
        return 100;
    }
}
