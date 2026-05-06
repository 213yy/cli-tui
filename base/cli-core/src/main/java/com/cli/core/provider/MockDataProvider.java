package com.cli.core.provider;

import java.util.*;
import java.util.function.Function;

/**
 * Mock 数据提供者 — 用于测试和演示
 * 支持自定义数据加载、变更通知
 */
public class MockDataProvider<T> extends AbstractDataProvider<T> {

    private final String name;
    private final Map<String, T> store = new LinkedHashMap<>();
    private Function<T, String> idExtractor;

    public MockDataProvider(String name) {
        this.name = name;
    }

    public MockDataProvider(String name, Function<T, String> idExtractor) {
        this.name = name;
        this.idExtractor = idExtractor;
    }

    /** 添加测试数据 */
    public MockDataProvider<T> addData(String id, T item) {
        store.put(id, item);
        return this;
    }

    /** 批量添加数据 */
    public MockDataProvider<T> addAll(Map<String, T> items) {
        store.putAll(items);
        return this;
    }

    @Override
    public List<T> load() throws DataException {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<T> loadById(String id) throws DataException {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void save(T item) throws DataException {
        String id = idExtractor != null ? idExtractor.apply(item) : UUID.randomUUID().toString();
        boolean isUpdate = store.containsKey(id);
        store.put(id, item);
        notifyChange(isUpdate ? ChangeType.UPDATED : ChangeType.ADDED, id, item);
    }

    @Override
    public void delete(String id) throws DataException {
        T removed = store.remove(id);
        if (removed != null) {
            notifyChange(ChangeType.DELETED, id, removed);
        }
    }

    @Override
    public String sourceName() {
        return name;
    }

    /** 当前数据条数 */
    public int size() {
        return store.size();
    }

    /** 清空数据 */
    public void clear() {
        store.clear();
    }
}
