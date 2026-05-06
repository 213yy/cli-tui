package com.cli.core.provider;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 数据抽象层 — 统一数据访问接口
 * 支持生命周期、健康检查、元数据、变更通知
 *
 * @param <T> 数据类型
 */
public interface DataProvider<T> {

    /** 加载全部数据 */
    List<T> load() throws DataException;

    /** 按 ID 加载单条 */
    Optional<T> loadById(String id) throws DataException;

    /** 保存单条 */
    void save(T item) throws DataException;

    /** 删除单条 */
    void delete(String id) throws DataException;

    /** 数据源名称（用于状态栏显示） */
    String sourceName();

    // ========== 生命周期 ==========

    /** 初始化（加载配置、建立连接等） */
    default void onInit() throws DataException {}

    /** 销毁（释放资源） */
    default void onDestroy() {}

    /** 是否已初始化 */
    default boolean isInitialized() { return true; }

    // ========== 健康检查 ==========

    /** 健康状态 */
    enum HealthStatus { HEALTHY, DEGRADED, UNHEALTHY, UNKNOWN }

    /** 健康检查结果 */
    record HealthResult(HealthStatus status, String message) {
        public static final HealthResult HEALTHY = new HealthResult(HealthStatus.HEALTHY, "OK");
        public static final HealthResult UNKNOWN = new HealthResult(HealthStatus.UNKNOWN, "未检查");
    }

    /** 执行健康检查 */
    default HealthResult checkHealth() { return HealthResult.HEALTHY; }

    // ========== 元数据 ==========

    /** 数据源类型 */
    enum SourceType { FILE, COMMAND, API, DATABASE, MEMORY, MOCK }

    /** 数据源元数据 */
    record ProviderMeta(
        SourceType type,
        String description,
        Map<String, String> properties
    ) {}

    /** 获取元数据 */
    default ProviderMeta getMeta() {
        return new ProviderMeta(SourceType.MEMORY, sourceName(), Map.of());
    }

    // ========== 优先级 ==========

    /** 优先级（越小越优先，默认 100） */
    default int priority() { return 100; }

    // ========== 变更通知 ==========

    /** 变更类型 */
    enum ChangeType { ADDED, UPDATED, DELETED, REFRESHED }

    /** 变更事件 */
    record ChangeEvent<T>(ChangeType type, String id, T item) {}

    /** 注册变更监听器 */
    default void addChangeListener(Consumer<ChangeEvent<T>> listener) {
        // 默认空实现，子类可覆盖
    }

    /** 移除变更监听器 */
    default void removeChangeListener(Consumer<ChangeEvent<T>> listener) {
        // 默认空实现，子类可覆盖
    }

    /** 通知变更（供子类调用） */
    default void notifyChange(ChangeType type, String id, T item) {
        // 默认空实现，子类可覆盖
    }
}
