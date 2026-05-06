package com.cli.core.util;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 字符串缓存 — 避免重复创建相同内容的字符串
 * 使用 WeakHashMap 防止内存泄漏
 */
public class StringCache {

    private static final StringCache INSTANCE = new StringCache();

    private final Map<Integer, WeakReference<String>> cache = new ConcurrentHashMap<>();

    private StringCache() {}

    public static StringCache getInstance() {
        return INSTANCE;
    }

    /**
     * 获取缓存的字符串（如果存在）
     * @param key 字符串内容的 hashCode
     * @return 缓存的字符串或 null
     */
    public String get(int key) {
        WeakReference<String> ref = cache.get(key);
        return ref != null ? ref.get() : null;
    }

    /**
     * 缓存字符串
     */
    public void put(String value) {
        if (value != null) {
            cache.put(value.hashCode(), new WeakReference<>(value));
        }
    }

    /**
     * 获取或创建字符串
     * 如果缓存中存在相同内容的字符串，返回缓存版本
     */
    public String intern(String value) {
        if (value == null) return null;
        String cached = get(value.hashCode());
        if (cached != null && cached.equals(value)) {
            return cached;
        }
        put(value);
        return value;
    }

    /**
     * 清空缓存
     */
    public void clear() {
        cache.clear();
    }

    /**
     * 当前缓存大小
     */
    public int size() {
        return cache.size();
    }
}
