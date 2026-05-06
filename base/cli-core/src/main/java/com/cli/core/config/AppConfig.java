package com.cli.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 统一配置管理 — 多来源优先级 + properties 格式
 *
 * 配置来源优先级（从高到低）：
 * 1. System.getProperty(key)
 * 2. System.getenv(key)
 * 3. properties 文件
 * 4. 硬编码默认值
 *
 * 持久化路径：%APPDATA%/cli-tui/config.properties 或 ~/.config/cli-tui/config.properties
 */
public class AppConfig {

    private static final String CONFIG_DIR_NAME = "cli-tui";
    private static final String CONFIG_FILE = "config.properties";
    private static final String ENV_PREFIX = "CLI_TUI_";

    private static volatile AppConfig instance;

    // 硬编码默认值
    private final Map<String, String> defaults = new LinkedHashMap<>();
    // 文件中的配置
    private final Properties fileProps = new Properties();
    // 运行时修改（覆盖文件配置）
    private final Map<String, String> overrides = new ConcurrentHashMap<>();
    // 变更监听器
    private final Map<String, List<Consumer<String>>> changeListeners = new ConcurrentHashMap<>();

    private AppConfig() {
        defaults.put("theme", "Default");
        defaults.put("borderStyle", "ASCII");
        defaults.put("language", "zh-CN");
    }

    /** 懒加载单例 */
    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) {
                    instance = new AppConfig();
                    instance.load();
                }
            }
        }
        return instance;
    }

    /** 获取配置目录 */
    public static Path getConfigDir() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isEmpty()) {
            return Path.of(appData, CONFIG_DIR_NAME);
        }
        String home = System.getProperty("user.home");
        return Path.of(home, ".config", CONFIG_DIR_NAME);
    }

    /** 获取配置文件路径 */
    public static Path getConfigFile() {
        return getConfigDir().resolve(CONFIG_FILE);
    }

    /** 从 properties 文件加载 */
    public void load() {
        Path file = getConfigFile();
        if (!Files.exists(file)) {
            return;
        }
        try (InputStream in = Files.newInputStream(file)) {
            fileProps.load(in);
        } catch (IOException e) {
            System.err.println("警告: 无法加载配置 " + file + ": " + e.getMessage());
        }
    }

    /** 持久化到 properties 文件 */
    public void save() {
        Path dir = getConfigDir();
        try {
            Files.createDirectories(dir);
            Path file = dir.resolve(CONFIG_FILE);
            // 合并 overrides 到 fileProps
            Properties merged = new Properties();
            merged.putAll(fileProps);
            merged.putAll(overrides);
            try (OutputStream out = Files.newOutputStream(file)) {
                merged.store(out, "cli-tui configuration");
            }
        } catch (IOException e) {
            System.err.println("警告: 无法保存配置 " + dir + ": " + e.getMessage());
        }
    }

    // ========== 多来源优先级解析 ==========

    /**
     * 按优先级获取配置值
     * System.getProperty > System.getenv > fileProps > overrides > defaults
     */
    public String resolve(String key) {
        // 1. System.getProperty
        String sysProp = System.getProperty(key);
        if (sysProp != null) return sysProp;

        // 2. System.getenv（将 . 替换为 _ 并大写）
        String envKey = ENV_PREFIX + key.replace(".", "_").toUpperCase();
        String envVal = System.getenv(envKey);
        if (envVal != null) return envVal;

        // 3. 运行时覆盖
        String override = overrides.get(key);
        if (override != null) return override;

        // 4. 文件配置
        String fileVal = fileProps.getProperty(key);
        if (fileVal != null) return fileVal;

        // 5. 默认值
        return defaults.get(key);
    }

    /** 获取配置值（带默认值） */
    public String getString(String key, String defaultValue) {
        String val = resolve(key);
        return val != null ? val : defaultValue;
    }

    /** 获取 int 配置值 */
    public int getInt(String key, int defaultValue) {
        String val = resolve(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** 获取 boolean 配置值 */
    public boolean getBoolean(String key, boolean defaultValue) {
        String val = resolve(key);
        if (val == null) return defaultValue;
        return Boolean.parseBoolean(val.trim());
    }

    /** 设置配置值（运行时覆盖 + 持久化） */
    public void set(String key, String value) {
        overrides.put(key, value);
        save();
        notifyListeners(key, value);
    }

    // ========== 便捷字段访问 ==========

    public String getTheme() { return getString("theme", "Default"); }

    public void setTheme(String theme) {
        set("theme", theme);
    }

    public String getBorderStyle() { return getString("borderStyle", "ASCII"); }

    public void setBorderStyle(String borderStyle) {
        set("borderStyle", borderStyle);
    }

    public String getLanguage() { return getString("language", "zh-CN"); }

    public void setLanguage(String language) {
        set("language", language);
    }

    // ========== 模块级配置 ==========

    /** 获取模块配置（如 monitor.refresh-interval） */
    public String getModuleConfig(String module, String key, String defaultValue) {
        return getString(module + "." + key, defaultValue);
    }

    public int getModuleInt(String module, String key, int defaultValue) {
        return getInt(module + "." + key, defaultValue);
    }

    public boolean getModuleBoolean(String module, String key, boolean defaultValue) {
        return getBoolean(module + "." + key, defaultValue);
    }

    public void setModuleConfig(String module, String key, String value) {
        set(module + "." + key, value);
    }

    // ========== 批量操作 ==========

    /** 获取所有有效配置（合并后的） */
    public Map<String, String> getAll() {
        Map<String, String> result = new LinkedHashMap<>();
        // 收集所有已知 key
        Set<String> allKeys = new LinkedHashSet<>();
        allKeys.addAll(defaults.keySet());
        allKeys.addAll(fileProps.stringPropertyNames());
        allKeys.addAll(overrides.keySet());
        for (String key : allKeys) {
            String val = resolve(key);
            if (val != null) {
                result.put(key, val);
            }
        }
        return result;
    }

    /** 获取 extras 映射（兼容旧代码） */
    public Map<String, Object> getExtras() {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : overrides.entrySet()) {
            result.put(e.getKey(), e.getValue());
        }
        return result;
    }

    // ========== 变更监听 ==========

    /** 注册变更监听器 */
    public void addChangeListener(String key, Consumer<String> listener) {
        changeListeners.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    /** 移除指定 key 的所有监听器 */
    public void removeChangeListeners(String key) {
        changeListeners.remove(key);
    }

    /** 移除指定监听器 */
    public void removeChangeListener(String key, Consumer<String> listener) {
        List<Consumer<String>> listeners = changeListeners.get(key);
        if (listeners != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners(String key, String value) {
        List<Consumer<String>> listeners = changeListeners.get(key);
        if (listeners != null) {
            for (Consumer<String> listener : listeners) {
                try {
                    listener.accept(value);
                } catch (Exception e) {
                    System.err.println("AppConfig: 监听器异常 [" + key + "] - " + e.getMessage());
                }
            }
        }
    }

    /** 清空运行时覆盖（测试用） */
    public void clearOverrides() {
        overrides.clear();
    }
}
