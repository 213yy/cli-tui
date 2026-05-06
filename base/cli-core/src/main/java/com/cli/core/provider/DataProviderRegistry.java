package com.cli.core.provider;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据提供者注册表 — 动态发现和管理 DataProvider
 * 支持按类型、名称查询，自动生命周期管理
 */
public class DataProviderRegistry {

    private static final DataProviderRegistry INSTANCE = new DataProviderRegistry();

    private final Map<String, DataProvider<?>> providers = new ConcurrentHashMap<>();

    private DataProviderRegistry() {}

    public static DataProviderRegistry getInstance() {
        return INSTANCE;
    }

    /** 注册数据提供者 */
    public void register(String name, DataProvider<?> provider) {
        providers.put(name, provider);
        try {
            provider.onInit();
        } catch (DataException e) {
            System.err.println("DataProvider 初始化失败 [" + name + "]: " + e.getMessage());
        }
    }

    /** 注销数据提供者 */
    public void unregister(String name) {
        DataProvider<?> provider = providers.remove(name);
        if (provider != null) {
            provider.onDestroy();
        }
    }

    /** 获取数据提供者 */
    @SuppressWarnings("unchecked")
    public <T> Optional<DataProvider<T>> get(String name) {
        return Optional.ofNullable((DataProvider<T>) providers.get(name));
    }

    /** 获取数据提供者（不存在则抛异常） */
    @SuppressWarnings("unchecked")
    public <T> DataProvider<T> getRequired(String name) throws DataException {
        DataProvider<?> provider = providers.get(name);
        if (provider == null) {
            throw new DataException("Registry", "未注册的DataProvider: " + name);
        }
        return (DataProvider<T>) provider;
    }

    /** 获取所有已注册的提供者 */
    public List<DataProvider<?>> getAll() {
        return List.copyOf(providers.values());
    }

    /** 按类型查询提供者 */
    public List<DataProvider<?>> getByType(DataProvider.SourceType type) {
        return providers.values().stream()
            .filter(p -> p.getMeta().type() == type)
            .toList();
    }

    /** 按优先级排序获取提供者 */
    public List<DataProvider<?>> getByPriority() {
        return providers.values().stream()
            .sorted(Comparator.comparingInt(DataProvider::priority))
            .toList();
    }

    /** 健康检查所有提供者 */
    public Map<String, DataProvider.HealthResult> checkAllHealth() {
        Map<String, DataProvider.HealthResult> results = new LinkedHashMap<>();
        for (Map.Entry<String, DataProvider<?>> entry : providers.entrySet()) {
            results.put(entry.getKey(), entry.getValue().checkHealth());
        }
        return results;
    }

    /** 已注册数量 */
    public int size() {
        return providers.size();
    }

    /** 清空（测试用） */
    public void clear() {
        providers.values().forEach(DataProvider::onDestroy);
        providers.clear();
    }
}
