package com.cli.core.api;

import com.cli.core.model.SessionSource;

import java.util.List;
import java.util.Set;

/**
 * 通用 Provider 接口
 * 定义会话发现和解析的标准化接口
 */
public interface Provider {

    /**
     * 提供者唯一名称
     */
    String name();

    /**
     * 显示名称
     */
    String displayName();

    /**
     * 提供者类型
     */
    Type getType();

    /**
     * 发现所有会话源
     */
    List<SessionSource> discoverSessions();

    /**
     * 创建会话解析器
     * @param source 会话源
     * @param seenKeys 已见过的会话ID（用于去重）
     * @return 解析器实例
     */
    Parser createParser(SessionSource source, Set<String> seenKeys);

    /**
     * 提供者类型枚举
     */
    enum Type {
        CODEBURN("codeburn"),
        LLMFIT("llmfit");

        private final String value;

        Type(String value) {
            this.value = value;
        }

        public String value() {
            return value;
        }
    }
}
