package com.cli.core.plugin;

import com.cli.core.config.AppConfig;
import com.cli.core.event.EventBus;
import com.cli.core.service.ServiceLocator;

/**
 * 插件上下文 — 提供插件可访问的系统服务
 */
public record PluginContext(
    AppConfig config,
    EventBus eventBus,
    ServiceLocator serviceLocator
) {
    public static PluginContext create() {
        return new PluginContext(
            AppConfig.getInstance(),
            EventBus.getInstance(),
            null // ServiceLocator 是静态工具类
        );
    }
}
