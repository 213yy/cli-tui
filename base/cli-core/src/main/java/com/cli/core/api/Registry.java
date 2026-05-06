package com.cli.core.api;

import com.cli.core.model.SessionSource;

import java.util.List;
import java.util.Optional;

/**
 * 提供者注册表接口
 */
public interface Registry {

    /**
     * 注册提供者
     */
    void register(Provider provider);

    /**
     * 获取所有提供者
     */
    List<Provider> getAll();

    /**
     * 按名称获取提供者
     */
    Optional<Provider> get(String name);

    /**
     * 按类型获取提供者
     */
    List<Provider> getByType(Provider.Type type);

    /**
     * 发现所有会话
     * @param filter 提供者名称过滤（null表示全部）
     */
    List<SessionSource> discoverAll(String filter);
}
