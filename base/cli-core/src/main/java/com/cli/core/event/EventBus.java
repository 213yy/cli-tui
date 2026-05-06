package com.cli.core.event;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * 轻量级事件总线 — 发布/订阅模式
 * 线程安全，支持同步发布和类型化订阅
 *
 * 使用方式：
 * <pre>
 * // 订阅
 * EventBus bus = EventBus.getInstance();
 * bus.subscribe(ThemeChangedEvent.class, e -> updateColors(e.colors()));
 *
 * // 发布
 * bus.publish(new ThemeChangedEvent(newColors));
 * </pre>
 */
public class EventBus {

    private static final EventBus INSTANCE = new EventBus();

    private final Map<Class<?>, List<Subscription<?>>> subscriptions = new ConcurrentHashMap<>();
    private final ExecutorService asyncExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "EventBus-Async");
        t.setDaemon(true);
        return t;
    });

    private EventBus() {}

    public static EventBus getInstance() {
        return INSTANCE;
    }

    /** 订阅指定类型的事件 */
    public <T> void subscribe(Class<T> eventType, Consumer<T> handler) {
        subscriptions.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>())
            .add(new Subscription<>(handler));
    }

    /** 取消订阅（需要传入原始 handler 引用） */
    public <T> void unsubscribe(Class<T> eventType, Consumer<T> handler) {
        List<Subscription<?>> subs = subscriptions.get(eventType);
        if (subs != null) {
            subs.removeIf(s -> s.handler == handler);
        }
    }

    /** 发布事件，同步通知所有订阅者 */
    @SuppressWarnings("unchecked")
    public <T> void publish(T event) {
        List<Subscription<?>> subs = subscriptions.get(event.getClass());
        if (subs == null) return;
        for (Subscription<?> sub : subs) {
            try {
                ((Subscription<T>) sub).handler.accept(event);
            } catch (Exception e) {
                // 订阅者异常不影响其他订阅者
                System.err.println("EventBus: 事件处理异常 - " + e.getMessage());
            }
        }
    }

    /** 异步发布事件，不阻塞调用线程 */
    public <T> CompletableFuture<Void> publishAsync(T event) {
        return CompletableFuture.runAsync(() -> publish(event), asyncExecutor);
    }

    /** 关闭异步执行器（应用退出时调用） */
    public void shutdown() {
        asyncExecutor.shutdown();
    }

    /** 清除所有订阅（测试用） */
    public void clear() {
        subscriptions.clear();
    }

    /** 获取指定类型的订阅数量 */
    public int subscriberCount(Class<?> eventType) {
        List<Subscription<?>> subs = subscriptions.get(eventType);
        return subs == null ? 0 : subs.size();
    }

    private record Subscription<T>(Consumer<T> handler) {}
}
