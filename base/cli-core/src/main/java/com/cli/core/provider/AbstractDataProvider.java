package com.cli.core.provider;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * DataProvider 基类 — 提供变更通知的默认实现
 * 子类只需在 save/delete 操作中调用 notifyChange() 即可触发监听器
 *
 * @param <T> 数据类型
 */
public abstract class AbstractDataProvider<T> implements DataProvider<T> {

    private final List<Consumer<ChangeEvent<T>>> listeners = new CopyOnWriteArrayList<>();

    @Override
    public void addChangeListener(Consumer<ChangeEvent<T>> listener) {
        listeners.add(listener);
    }

    @Override
    public void removeChangeListener(Consumer<ChangeEvent<T>> listener) {
        listeners.remove(listener);
    }

    @Override
    public void notifyChange(ChangeType type, String id, T item) {
        ChangeEvent<T> event = new ChangeEvent<>(type, id, item);
        for (Consumer<ChangeEvent<T>> listener : listeners) {
            try {
                listener.accept(event);
            } catch (Exception e) {
                System.err.println("[" + sourceName() + "] 监听器异常: " + e.getMessage());
            }
        }
    }
}
