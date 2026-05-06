package com.cli.core.api;

/**
 * 解析记录接口
 * 定义所有解析器返回记录的标准接口
 */
public interface ParsedRecord {

    String sessionId();
    String provider();
    String model();
    long inputTokens();
    long outputTokens();
    long cacheCreationInputTokens();
    long cacheReadInputTokens();
    double costUSD();
    String timestamp();
    String project();

    /**
     * 计算总输入 tokens
     */
    default long totalInputTokens() {
        return inputTokens() + cacheCreationInputTokens() + cacheReadInputTokens();
    }

    /**
     * 计算总 tokens
     */
    default long totalTokens() {
        return totalInputTokens() + outputTokens();
    }
}
