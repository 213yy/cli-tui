package com.cli.core.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 轻量级服务定位器 — 替代完整 DI 框架
 * 线程安全，支持单例和工厂两种注册模式
 *
 * 使用方式：
 * <pre>
 * // 注册单例
 * ServiceLocator.register(AppConfig.class, AppConfig.getInstance());
 *
 * // 注册工厂（每次获取创建新实例）
 * ServiceLocator.registerFactory(DataProvider.class, () -> new FileDataProvider(...));
 *
 * // 获取服务
 * AppConfig config = ServiceLocator.get(AppConfig.class);
 * </pre>
 */
public final class ServiceLocator {

    private static final Map<Class<?>, Object> singletons = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Supplier<?>> factories = new ConcurrentHashMap<>();

    private ServiceLocator() {}

    /** 注册单例实例 */
    public static <T> void register(Class<T> type, T instance) {
        singletons.put(type, instance);
    }

    /** 注册工厂（每次 get 创建新实例） */
    public static <T> void registerFactory(Class<T> type, Supplier<T> factory) {
        factories.put(type, factory);
    }

    /** 获取服务（单例优先，其次工厂，否则空） */
    @SuppressWarnings("unchecked")
    public static <T> Optional<T> tryGet(Class<T> type) {
        // 1. 单例
        Object singleton = singletons.get(type);
        if (singleton != null) {
            return Optional.of((T) singleton);
        }
        // 2. 工厂
        Supplier<?> factory = factories.get(type);
        if (factory != null) {
            return Optional.of((T) factory.get());
        }
        return Optional.empty();
    }

    /** 获取服务（不存在则抛异常） */
    public static <T> T get(Class<T> type) {
        return tryGet(type).orElseThrow(
            () -> new ServiceNotFoundException(type)
        );
    }

    /** 获取服务（不存在返回默认值） */
    public static <T> T getOrDefault(Class<T> type, T defaultValue) {
        return tryGet(type).orElse(defaultValue);
    }

    /** 检查服务是否已注册 */
    public static boolean isRegistered(Class<?> type) {
        return singletons.containsKey(type) || factories.containsKey(type);
    }

    /** 注销服务 */
    public static void unregister(Class<?> type) {
        singletons.remove(type);
        factories.remove(type);
    }

    /** 清除所有注册（测试用） */
    public static void clear() {
        singletons.clear();
        factories.clear();
    }
}
