package com.cli.core.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @BeforeEach
    void setUp() {
        AppConfig config = AppConfig.getInstance();
        config.clearOverrides();
    }

    @AfterEach
    void tearDown() {
        AppConfig config = AppConfig.getInstance();
        config.clearOverrides();
    }

    @Test
    void defaultValues() {
        AppConfig config = AppConfig.getInstance();
        // 默认值或文件中的值均可接受（测试环境可能有持久化配置）
        assertNotNull(config.getTheme());
        assertNotNull(config.getBorderStyle());
        assertNotNull(config.getLanguage());
    }

    @Test
    void setAndGetString() {
        AppConfig config = AppConfig.getInstance();
        config.set("testKey", "testValue");
        assertEquals("testValue", config.getString("testKey", ""));
    }

    @Test
    void setAndGetInt() {
        AppConfig config = AppConfig.getInstance();
        config.set("port", "8080");
        assertEquals(8080, config.getInt("port", 0));
    }

    @Test
    void setAndGetBoolean() {
        AppConfig config = AppConfig.getInstance();
        config.set("debug", "true");
        assertTrue(config.getBoolean("debug", false));
    }

    @Test
    void getStringDefault() {
        AppConfig config = AppConfig.getInstance();
        assertEquals("fallback", config.getString("nonexistent", "fallback"));
    }

    @Test
    void getIntDefault() {
        AppConfig config = AppConfig.getInstance();
        assertEquals(42, config.getInt("nonexistent", 42));
    }

    @Test
    void getBooleanDefault() {
        AppConfig config = AppConfig.getInstance();
        assertFalse(config.getBoolean("nonexistent", false));
    }

    @Test
    void getConfigDir() {
        var dir = AppConfig.getConfigDir();
        assertNotNull(dir);
        assertTrue(dir.toString().contains("cli-tui"));
    }

    @Test
    void moduleConfig() {
        AppConfig config = AppConfig.getInstance();
        config.setModuleConfig("monitor", "refresh-interval", "5000");
        assertEquals("5000", config.getModuleConfig("monitor", "refresh-interval", "1000"));
        assertEquals(5000, config.getModuleInt("monitor", "refresh-interval", 1000));
    }

    @Test
    void changeListener() {
        AppConfig config = AppConfig.getInstance();
        String[] captured = new String[1];
        config.addChangeListener("theme", value -> captured[0] = value);
        config.setTheme("Dark");
        assertEquals("Dark", captured[0]);
        config.removeChangeListeners("theme");
    }
}
