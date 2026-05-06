package com.cli.core.api;

import java.util.Iterator;

/**
 * 会话解析器接口
 * 使用迭代器模式，支持批量解析
 */
public interface Parser extends Iterator<ParsedRecord> {

    /**
     * 重置解析器
     */
    void reset();
}
