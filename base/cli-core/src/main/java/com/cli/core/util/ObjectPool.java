package com.cli.core.util;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

/**
 * 对象池 — 复用昂贵对象，减少 GC 压力
 * 线程安全，适用于 StringBuilder、缓冲区等场景
 *
 * @param <T> 池化对象类型
 */
public class ObjectPool<T> {

    private final ConcurrentLinkedQueue<T> pool = new ConcurrentLinkedQueue<>();
    private final Supplier<T> factory;
    private final java.util.function.Consumer<T> resetter;
    private final int maxSize;

    /**
     * @param factory  对象工厂
     * @param resetter 重置对象状态的函数
     * @param maxSize  池最大容量
     */
    public ObjectPool(Supplier<T> factory, java.util.function.Consumer<T> resetter, int maxSize) {
        this.factory = factory;
        this.resetter = resetter;
        this.maxSize = maxSize;
    }

    /** 创建 StringBuilder 池 */
    public static ObjectPool<StringBuilder> stringBuilderPool(int initialCapacity, int maxSize) {
        return new ObjectPool<>(
            () -> new StringBuilder(initialCapacity),
            sb -> sb.setLength(0),
            maxSize
        );
    }

    /** 从池中借用对象 */
    public T borrow() {
        T obj = pool.poll();
        if (obj == null) {
            obj = factory.get();
        }
        return obj;
    }

    /** 归还对象到池 */
    public void release(T obj) {
        if (obj == null) return;
        resetter.accept(obj);
        if (pool.size() < maxSize) {
            pool.offer(obj);
        }
    }

    /** 当前池大小 */
    public int size() {
        return pool.size();
    }

    /** 清空池 */
    public void clear() {
        pool.clear();
    }
}
