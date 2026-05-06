package com.cli.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 成本估算
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostEstimate {
    private double totalCostUSD;
    private double costPerCall;
    private double costPerEdit;
    private long totalCalls;
    private long totalTokens;

    /**
     * 创建空估算
     */
    public static CostEstimate empty() {
        return CostEstimate.builder()
            .totalCostUSD(0)
            .costPerCall(0)
            .costPerEdit(0)
            .totalCalls(0)
            .totalTokens(0)
            .build();
    }
}
