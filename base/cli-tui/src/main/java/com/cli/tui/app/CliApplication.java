package com.cli.tui.app;

import com.cli.tui.TuiApp;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

import java.util.*;

/**
 * TUI 应用启动基类 — 消除 Main.java 样板代码
 * 支持基本参数解析（--help, --version, 自定义参数）
 */
public abstract class CliApplication {

    /** 应用名称（用于错误信息） */
    protected abstract String getAppName();

    /** 创建 TuiApp 实例（无参版，适用于 DashboardApp 子类） */
    protected TuiApp createTuiApp() {
        return null;
    }

    /** 创建 TuiApp 实例（带 Terminal 参数，适用于直接 TuiApp 子类） */
    protected TuiApp createTuiApp(Terminal terminal) {
        return null;
    }

    /** 创建 TuiApp 实例（带 Terminal + NonBlockingReader，适用于需要 reader 的应用） */
    protected TuiApp createTuiApp(Terminal terminal, NonBlockingReader reader) {
        return null;
    }

    /** 应用版本（可覆盖） */
    protected String getAppVersion() {
        return "1.0.0";
    }

    /** 应用描述（可覆盖，用于 --help） */
    protected String getAppDescription() {
        return "";
    }

    /** 启动前回调（可覆盖，用于预加载数据等） */
    protected void onBeforeStart() {}

    /** 处理自定义参数（可覆盖） */
    protected boolean handleArgs(Map<String, String> options, List<String> positional) {
        return false; // 返回 true 表示不需要启动 TUI
    }

    /** 启动应用 */
    public void run(String[] args) {
        // 解析参数
        Map<String, String> options = new LinkedHashMap<>();
        List<String> positional = new ArrayList<>();
        parseArgs(args, options, positional);

        // 内置参数处理
        if (options.containsKey("help") || options.containsKey("h")) {
            printHelp();
            return;
        }
        if (options.containsKey("version") || options.containsKey("V")) {
            System.out.println(getAppName() + " " + getAppVersion());
            return;
        }

        // 自定义参数处理
        if (handleArgs(options, positional)) {
            return;
        }

        onBeforeStart();
        try {
            Terminal terminal = TuiApp.createTerminal();
            NonBlockingReader reader = terminal.reader();
            // 优先使用 (Terminal, NonBlockingReader) 重载
            TuiApp app = createTuiApp(terminal, reader);
            if (app == null) {
                app = createTuiApp(terminal);
            }
            if (app == null) {
                app = createTuiApp();
            }
            if (app == null) {
                System.err.println(getAppName() + ": createTuiApp() 返回 null");
                return;
            }
            app.setTerminal(terminal);
            app.setReader(reader);
            app.run();
        } catch (Exception e) {
            System.err.println(getAppName() + " 错误: " + e.getMessage());
        }
    }

    /** 解析命令行参数 */
    private void parseArgs(String[] args, Map<String, String> options, List<String> positional) {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--")) {
                String key = arg.substring(2);
                if (key.contains("=")) {
                    String[] parts = key.split("=", 2);
                    options.put(parts[0], parts[1]);
                } else if (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                    options.put(key, args[++i]);
                } else {
                    options.put(key, "true");
                }
            } else if (arg.startsWith("-") && arg.length() > 1) {
                String key = arg.substring(1);
                if (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                    options.put(key, args[++i]);
                } else {
                    options.put(key, "true");
                }
            } else {
                positional.add(arg);
            }
        }
    }

    /** 打印帮助信息 */
    protected void printHelp() {
        System.out.println(getAppName() + " " + getAppVersion());
        String desc = getAppDescription();
        if (!desc.isEmpty()) {
            System.out.println(desc);
        }
        System.out.println();
        System.out.println("用法: " + getAppName().toLowerCase().replace(" ", "-") + " [选项]");
        System.out.println();
        System.out.println("选项:");
        System.out.println("  -h, --help      显示帮助信息");
        System.out.println("  -V, --version   显示版本号");
    }
}
