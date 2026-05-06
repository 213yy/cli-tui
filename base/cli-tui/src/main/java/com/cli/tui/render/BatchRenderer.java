package com.cli.tui.render;

import java.util.ArrayList;
import java.util.List;

/**
 * 批量渲染器 — 合并多次渲染输出为单次写入
 * 减少终端 I/O 次数，提升渲染性能
 */
public class BatchRenderer {

    private final List<String> pendingLines = new ArrayList<>();
    private final StringBuilder buffer = new StringBuilder(4096);
    private boolean batching = false;

    /** 开始批量渲染 */
    public void beginBatch() {
        batching = true;
        pendingLines.clear();
        buffer.setLength(0);
    }

    /** 添加渲染输出到批次 */
    public void addRender(String output) {
        if (batching) {
            pendingLines.add(output);
        } else {
            // 非批量模式直接追加到 buffer
            buffer.append(output);
        }
    }

    /** 结束批量渲染，返回合并后的输出 */
    public String endBatch() {
        if (!batching) {
            String result = buffer.toString();
            buffer.setLength(0);
            return result;
        }

        // 合并所有待渲染内容
        for (String line : pendingLines) {
            buffer.append(line);
        }

        String result = buffer.toString();
        pendingLines.clear();
        buffer.setLength(0);
        batching = false;
        return result;
    }

    /** 是否在批量模式 */
    public boolean isBatching() {
        return batching;
    }

    /** 获取当前缓冲区大小 */
    public int bufferSize() {
        return buffer.length();
    }
}
