package com.cli.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token 使用量
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenUsage {
    private long inputTokens;
    private long outputTokens;
    private long cacheCreationInputTokens;
    private long cacheReadInputTokens;
    private long webSearchRequests;

    /**
     * 总输入 Token（包括缓存）
     */
    public long totalInputTokens() {
        return inputTokens + cacheCreationInputTokens + cacheReadInputTokens;
    }

    /**
     * 总 Token
     */
    public long totalTokens() {
        return totalInputTokens() + outputTokens;
    }

    /**
     * 缓存命中率
     */
    public double cacheHitRate() {
        long total = totalInputTokens();
        if (total == 0) return 0;
        return (double) cacheReadInputTokens / total * 100;
    }
}
