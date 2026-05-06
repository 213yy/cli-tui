package com.cli.core.provider;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataExceptionTest {

    @Test
    void withCause() {
        var cause = new RuntimeException("root");
        var ex = new DataException("test-source", "操作失败", cause);

        assertEquals("test-source", ex.getSource());
        assertEquals("操作失败", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void withoutCause() {
        var ex = new DataException("file-db", "文件不存在");

        assertEquals("file-db", ex.getSource());
        assertEquals("文件不存在", ex.getMessage());
        assertNull(ex.getCause());
    }
}
