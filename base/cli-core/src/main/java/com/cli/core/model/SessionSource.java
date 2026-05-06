package com.cli.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会话数据源
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionSource {
    /**
     * 数据路径
     */
    private String path;
    /**
     * 项目名称
     */
    private String project;
    /**
     * 提供者名称
     */
    private String provider;
    /**
     * 会话ID
     */
    private String sessionId;
    /**
     * 提供者类型
     */
    private com.cli.core.api.Provider.Type type;
}
