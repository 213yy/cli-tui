package com.cli.core.cache;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * 多策略缓存管理器
 * 支持 LRU/LFU/FIFO/TTL 策略
 */
public class CacheManager {

    /** 缓存策略 */
    public enum Strategy {
        /** 最近最少使用 */
        LRU,
        /** 最不经常使用 */
        LFU,
        /** 先进先出 */
        FIFO,
        /** 仅 TTL 过期 */
        TTL
    }

    private final Strategy strategy;
    private final long ttlMs;
    private final int maxEntries;
    private final Map<String, CacheEntry> cache;
    private final AtomicInteger hits = new AtomicInteger(0);
    private final AtomicInteger misses = new AtomicInteger(0);

    // LFU 频率计数
    private final Map<String, AtomicInteger> accessCount = new ConcurrentHashMap<>();

    public CacheManager() {
        this(Strategy.LRU, 60_000, 100);
    }

    public CacheManager(Strategy strategy, long ttlMs, int maxEntries) {
        this.strategy = strategy;
        this.ttlMs = ttlMs;
        this.maxEntries = maxEntries;
        this.cache = createCache(strategy);
    }

    private Map<String, CacheEntry> createCache(Strategy strategy) {
        return switch (strategy) {
            case LRU -> new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                    return size() > maxEntries;
                }
            };
            case LFU, FIFO, TTL -> new ConcurrentHashMap<>();
        };
    }

    /**
     * 获取缓存值
     */
    public <T> Optional<T> get(String key, Class<T> type) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            misses.incrementAndGet();
            return Optional.empty();
        }
        if (isExpired(entry)) {
            cache.remove(key);
            accessCount.remove(key);
            misses.incrementAndGet();
            return Optional.empty();
        }
        hits.incrementAndGet();
        if (strategy == Strategy.LFU) {
            accessCount.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
        }
        entry.lastAccess = System.currentTimeMillis();
        return Optional.ofNullable(type.cast(entry.data));
    }

    /**
     * 放入缓存
     */
    public <T> void put(String key, T data) {
        cleanup();
        if (strategy == Strategy.LFU && cache.size() >= maxEntries) {
            evictLFU();
        } else if (strategy == Strategy.FIFO && cache.size() >= maxEntries) {
            evictFIFO();
        } else if (strategy == Strategy.TTL && cache.size() >= maxEntries) {
            evictExpired();
        }
        cache.put(key, new CacheEntry(data, System.currentTimeMillis()));
        if (strategy == Strategy.LFU) {
            accessCount.put(key, new AtomicInteger(1));
        }
    }

    /**
     * 带自动加载的获取
     */
    @SuppressWarnings("unchecked")
    public <T> T getOrLoad(String key, Class<T> type, Function<String, T> loader) {
        Optional<T> cached = get(key, type);
        if (cached.isPresent()) {
            return cached.get();
        }
        T value = loader.apply(key);
        if (value != null) {
            put(key, value);
        }
        return value;
    }

    /**
     * 批量获取
     */
    public <T> Map<String, T> getAll(Class<T> type, String... keys) {
        Map<String, T> result = new LinkedHashMap<>();
        for (String key : keys) {
            get(key, type).ifPresent(v -> result.put(key, v));
        }
        return result;
    }

    /**
     * 批量放入
     */
    public <T> void putAll(Map<String, T> entries) {
        for (Map.Entry<String, T> e : entries.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    /**
     * 使缓存失效
     */
    public void invalidate(String key) {
        cache.remove(key);
        accessCount.remove(key);
    }

    /**
     * 按前缀批量失效
     */
    public void invalidateByPrefix(String prefix) {
        cache.keySet().removeIf(k -> k.startsWith(prefix));
        accessCount.keySet().removeIf(k -> k.startsWith(prefix));
    }

    /**
     * 清空所有缓存
     */
    public void clear() {
        cache.clear();
        accessCount.clear();
    }

    /**
     * 缓存统计
     */
    public CacheStats getStats() {
        return new CacheStats(cache.size(), maxEntries, hits.get(), misses.get(), strategy);
    }

    /**
     * 清理过期条目
     */
    private void cleanup() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(e -> isExpired(e.getValue()));
    }

    private boolean isExpired(CacheEntry entry) {
        return System.currentTimeMillis() - entry.ts > ttlMs;
    }

    private void evictLFU() {
        if (cache.isEmpty()) return;
        String minKey = null;
        int minCount = Integer.MAX_VALUE;
        for (Map.Entry<String, AtomicInteger> e : accessCount.entrySet()) {
            int count = e.getValue().get();
            if (count < minCount && cache.containsKey(e.getKey())) {
                minCount = count;
                minKey = e.getKey();
            }
        }
        if (minKey != null) {
            cache.remove(minKey);
            accessCount.remove(minKey);
        }
    }

    private void evictFIFO() {
        if (cache.isEmpty()) return;
        String oldestKey = null;
        long oldestTime = Long.MAX_VALUE;
        for (Map.Entry<String, CacheEntry> e : cache.entrySet()) {
            if (e.getValue().ts < oldestTime) {
                oldestTime = e.getValue().ts;
                oldestKey = e.getKey();
            }
        }
        if (oldestKey != null) {
            cache.remove(oldestKey);
            accessCount.remove(oldestKey);
        }
    }

    private void evictExpired() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(e -> now - e.getValue().ts > ttlMs);
    }

    /**
     * 缓存条目
     */
    private static class CacheEntry {
        final Object data;
        final long ts;
        long lastAccess;

        CacheEntry(Object data, long ts) {
            this.data = data;
            this.ts = ts;
            this.lastAccess = ts;
        }
    }

    /**
     * 缓存统计信息
     */
    public record CacheStats(int size, int capacity, long hits, long misses, Strategy strategy) {
        public double hitRate() {
            long total = hits + misses;
            return total == 0 ? 0.0 : (double) hits / total;
        }
    }
}
