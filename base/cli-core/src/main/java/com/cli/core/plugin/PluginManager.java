package com.cli.core.plugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件管理器 — 基于 ServiceLoader 自动发现和管理插件
 * 支持扩展点查询
 */
public class PluginManager {

    private final List<Plugin> plugins = new ArrayList<>();
    private final PluginContext context;
    private boolean loaded = false;

    // 扩展点注册表
    private final Map<Class<?>, List<Object>> extensionPoints = new ConcurrentHashMap<>();

    public PluginManager() {
        this(PluginContext.create());
    }

    public PluginManager(PluginContext context) {
        this.context = context;
    }

    /** 手动注册插件（用于演示和测试） */
    public void registerPlugin(Plugin plugin) {
        if (plugins.stream().noneMatch(p -> p.id().equals(plugin.id()))) {
            plugins.add(plugin);
        }
    }

    /** 加载并初始化所有插件 */
    public void loadPlugins() {
        if (loaded) return;

        ServiceLoader<Plugin> loader = ServiceLoader.load(Plugin.class);
        for (Plugin plugin : loader) {
            registerPlugin(plugin);
        }

        // 按优先级排序
        plugins.sort(Comparator.comparingInt(Plugin::priority));

        // 初始化
        for (Plugin plugin : plugins) {
            try {
                plugin.onInit(context);
            } catch (Exception e) {
                System.err.println("插件初始化失败 [" + plugin.id() + "]: " + e.getMessage());
            }
        }

        loaded = true;
    }

    /** 关闭所有插件 */
    public void shutdownPlugins() {
        for (Plugin plugin : plugins) {
            try {
                plugin.onDestroy();
            } catch (Exception e) {
                System.err.println("插件关闭异常 [" + plugin.id() + "]: " + e.getMessage());
            }
        }
        plugins.clear();
        extensionPoints.clear();
        loaded = false;
    }

    /** 获取所有已加载插件 */
    public List<Plugin> getPlugins() {
        return List.copyOf(plugins);
    }

    /** 按 ID 查找插件 */
    public Plugin getPlugin(String id) {
        return plugins.stream()
            .filter(p -> p.id().equals(id))
            .findFirst()
            .orElse(null);
    }

    /** 已加载插件数量 */
    public int pluginCount() {
        return plugins.size();
    }

    // ========== 扩展点 ==========

    /** 注册扩展点实现 */
    public <T> void registerExtension(Class<T> extensionType, T implementation) {
        extensionPoints.computeIfAbsent(extensionType, k -> new ArrayList<>()).add(implementation);
    }

    /** 查询扩展点实现 */
    @SuppressWarnings("unchecked")
    public <T> List<T> getExtensions(Class<T> extensionType) {
        List<Object> extensions = extensionPoints.get(extensionType);
        if (extensions == null) return List.of();
        return extensions.stream()
            .filter(extensionType::isInstance)
            .map(e -> (T) e)
            .toList();
    }

    /** 查询第一个扩展点实现 */
    public <T> Optional<T> getExtension(Class<T> extensionType) {
        return getExtensions(extensionType).stream().findFirst();
    }

    /** 按类型查找插件 */
    @SuppressWarnings("unchecked")
    public <T extends Plugin> List<T> getPlugins(Class<T> type) {
        return plugins.stream()
            .filter(type::isInstance)
            .map(p -> (T) p)
            .toList();
    }
}
