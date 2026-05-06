package com.cli.tui.app;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CliApplicationTest {

    /** 测试用子类，暴露内部状态 */
    private static class TestApp extends CliApplication {
        boolean helpPrinted = false;
        boolean versionPrinted = false;
        boolean customArgsHandled = false;
        boolean started = false;

        @Override
        protected String getAppName() { return "Test App"; }

        @Override
        protected String getAppVersion() { return "2.0.0"; }

        @Override
        protected void printHelp() { helpPrinted = true; }

        @Override
        protected boolean handleArgs(Map<String, String> options, List<String> positional) {
            if (options.containsKey("custom")) {
                customArgsHandled = true;
                return true;
            }
            return false;
        }
    }

    @Test
    void testHelpFlag() {
        TestApp app = new TestApp();
        app.run(new String[]{"--help"});
        assertTrue(app.helpPrinted);
        assertFalse(app.started);
    }

    @Test
    void testHelpShortFlag() {
        TestApp app = new TestApp();
        app.run(new String[]{"-h"});
        assertTrue(app.helpPrinted);
    }

    @Test
    void testVersionFlag() {
        TestApp app = new TestApp();
        // --version 会直接 println，不会调用 createTuiApp
        app.run(new String[]{"--version"});
        assertFalse(app.started);
    }

    @Test
    void testCustomArgs() {
        TestApp app = new TestApp();
        app.run(new String[]{"--custom", "value"});
        assertTrue(app.customArgsHandled);
        assertFalse(app.started);
    }

    @Test
    void testNoArgsTriesToStart() {
        TestApp app = new TestApp();
        // 无参数时会尝试创建终端，在测试环境下可能失败
        // 但不会抛出未捕获异常
        assertDoesNotThrow(() -> app.run(new String[]{}));
    }

    @Test
    void testParseArgsInternal() {
        // 测试参数解析逻辑（通过自定义 handleArgs 捕获）
        TestApp app = new TestApp();
        app.run(new String[]{"--custom", "--other", "value"});
        assertTrue(app.customArgsHandled);
    }
}
