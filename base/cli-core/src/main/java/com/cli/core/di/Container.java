package com.cli.core.di;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 轻量级 DI 容器 — 注解驱动
 * 支持 @Component 自动注册和 @Inject 字段注入
 */
public class Container {

    private final Map<Class<?>, Object> instances = new ConcurrentHashMap<>();
    private final Map<Class<?>, Class<?>> bindings = new ConcurrentHashMap<>();

    /** 注册实例 */
    public <T> void register(Class<T> type, T instance) {
        instances.put(type, instance);
    }

    /** 注册类型绑定（接口 → 实现类） */
    public <T> void register(Class<T> interfaceType, Class<? extends T> implementationType) {
        bindings.put(interfaceType, implementationType);
    }

    /** 自动注册带 @Component 注解的类 */
    public void registerComponent(Class<?> type) {
        if (type.isAnnotationPresent(Component.class)) {
            try {
                Object instance = createInstance(type);
                instances.put(type, instance);
            } catch (Exception e) {
                throw new RuntimeException("无法创建组件: " + type.getName(), e);
            }
        }
    }

    /** 获取实例 */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> tryGet(Class<T> type) {
        // 1. 直接实例
        Object instance = instances.get(type);
        if (instance != null) {
            return Optional.of((T) instance);
        }

        // 2. 类型绑定
        Class<?> implType = bindings.get(type);
        if (implType != null) {
            instance = instances.get(implType);
            if (instance != null) {
                return Optional.of((T) instance);
            }
            // 创建新实例
            try {
                instance = createInstance(implType);
                instances.put(implType, instance);
                return Optional.of((T) instance);
            } catch (Exception e) {
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    /** 获取实例（不存在则抛异常） */
    public <T> T get(Class<T> type) {
        return tryGet(type).orElseThrow(
            () -> new RuntimeException("未注册的类型: " + type.getName())
        );
    }

    /** 创建实例并注入依赖 */
    @SuppressWarnings("unchecked")
    private <T> Object createInstance(Class<T> type) throws Exception {
        // 查找带 @Inject 的构造函数
        Constructor<?> injectConstructor = null;
        for (Constructor<?> ctor : type.getDeclaredConstructors()) {
            if (ctor.isAnnotationPresent(Inject.class)) {
                injectConstructor = ctor;
                break;
            }
        }

        Object instance;
        if (injectConstructor != null) {
            // 构造函数注入
            Class<?>[] paramTypes = injectConstructor.getParameterTypes();
            Object[] params = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                params[i] = get(paramTypes[i]);
            }
            injectConstructor.setAccessible(true);
            instance = injectConstructor.newInstance(params);
        } else {
            // 默认构造函数
            Constructor<T> defaultCtor = type.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            instance = defaultCtor.newInstance();
        }

        // 字段注入
        for (Field field : type.getDeclaredFields()) {
            if (field.isAnnotationPresent(Inject.class)) {
                field.setAccessible(true);
                Object dependency = get(field.getType());
                field.set(instance, dependency);
            }
        }

        return instance;
    }

    /** 清空容器（测试用） */
    public void clear() {
        instances.clear();
        bindings.clear();
    }

    /** 已注册实例数 */
    public int size() {
        return instances.size();
    }
}
