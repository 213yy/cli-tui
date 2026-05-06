package com.cli.core.error;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ErrorHandlerTest {

    private final PrintStream originalErr = System.err;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp() {
        captured = new ByteArrayOutputStream();
        ErrorHandler.setErrorStream(new PrintStream(captured));
        ErrorHandler.setListener(null);
    }

    @AfterEach
    void tearDown() {
        ErrorHandler.setErrorStream(originalErr);
        ErrorHandler.setListener(null);
    }

    @Test
    void reportWithException() {
        ErrorHandler.report("数据加载失败", new RuntimeException("file not found"));

        String output = captured.toString();
        assertTrue(output.contains("数据加载失败"));
        assertTrue(output.contains("file not found"));
    }

    @Test
    void reportWithoutException() {
        ErrorHandler.report("操作完成");

        String output = captured.toString();
        assertTrue(output.contains("操作完成"));
    }

    @Test
    void listenerReceivesError() {
        String[] received = new String[2];
        ErrorHandler.setListener((msg, ex) -> {
            received[0] = msg;
            received[1] = ex != null ? ex.getMessage() : null;
        });

        ErrorHandler.report("测试错误", new RuntimeException("boom"));

        assertEquals("测试错误", received[0]);
        assertEquals("boom", received[1]);
    }

    @Test
    void logDoesNotNotifyListener() {
        String[] received = new String[1];
        ErrorHandler.setListener((msg, ex) -> received[0] = msg);

        ErrorHandler.log("静默日志", new RuntimeException("test"));

        assertNull(received[0]);
        assertTrue(captured.toString().contains("静默日志"));
    }
}
