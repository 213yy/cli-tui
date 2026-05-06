package com.cli.tui;

import com.cli.core.config.AppConfig;
import com.cli.core.error.ErrorHandler;
import com.cli.core.event.BorderStyleChangedEvent;
import com.cli.core.event.EventBus;
import com.cli.core.event.ThemeChangedEvent;
import com.cli.core.plugin.PluginManager;
import com.cli.core.service.ServiceLocator;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.FocusManager;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.layout.LayoutManager;
import com.cli.tui.theme.BorderChars;
import com.cli.tui.theme.BorderStyle;
import com.cli.tui.theme.Theme;
import com.cli.tui.theme.ThemeColors;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import org.jline.utils.NonBlockingReader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * TUI 应用抽象基类
 * 提供 Terminal 管理、事件循环、主题切换、窗口 resize 检测
 * 子类只需实现布局初始化和渲染逻辑
 */
public abstract class TuiApp {

    protected Terminal terminal;
    protected NonBlockingReader reader;
    protected FocusManager focusManager;
    protected Theme currentTheme = Theme.DEFAULT;
    protected ThemeColors colors;
    protected BorderStyle currentBorderStyle = BorderStyle.ASCII;
    protected BorderChars borderChars = BorderChars.of(BorderStyle.ASCII);
    protected int width, height;
    protected boolean running = true;

    // 统一布局管理器
    protected final LayoutManager layout = new LayoutManager();

    // 上次尺寸，用于检测 resize
    private int lastWidth = 0, lastHeight = 0;

    // 脏标记：只有 dirty=true 时才重绘，避免无差别刷新导致抖动
    private boolean dirty = true;

    // 上一帧数据，用于 diff 渲染
    private String[] lastFrame = null;

    // 复用 StringBuilder 减少 GC 压力
    private final StringBuilder renderBuffer = new StringBuilder(4096);

    // 最近错误信息（子类可在状态栏展示）
    protected volatile String lastError;
    private long errorTimestamp;

    // 插件管理器
    protected PluginManager pluginManager;

    // 动画间隔（毫秒）
    protected int animationInterval = 50;

    // 已注册组件列表：自动传播主题和边框风格
    protected final List<com.cli.tui.component.BaseComponent> registeredComponents = new ArrayList<>();

    protected TuiApp() {
        // 从 AppConfig 加载用户偏好
        AppConfig config = AppConfig.getInstance();
        this.currentTheme = Theme.fromLabel(config.getTheme());
        this.currentBorderStyle = BorderStyle.fromLabel(config.getBorderStyle());
        this.colors = currentTheme.colors();
        this.borderChars = BorderChars.of(currentBorderStyle);
        this.focusManager = new FocusManager();
        // 注册核心服务
        ServiceLocator.register(AppConfig.class, config);
        ServiceLocator.register(EventBus.class, EventBus.getInstance());
    }

    /** 设置终端（供 CliApplication 使用） */
    public void setTerminal(Terminal terminal) {
        this.terminal = terminal;
    }

    /** 设置输入读取器（供 CliApplication 使用） */
    public void setReader(NonBlockingReader reader) {
        this.reader = reader;
    }

    /**
     * 注册组件 — 主题/边框切换时自动传播
     * 子类在 initLayout() 中调用此方法注册所有需要主题传播的组件
     */
    protected void registerComponent(com.cli.tui.component.BaseComponent comp) {
        if (comp != null && !registeredComponents.contains(comp)) {
            registeredComponents.add(comp);
        }
    }

    /**
     * 清空已注册组件列表（resize 时在 initLayout 前调用）
     */
    protected void clearRegisteredComponents() {
        registeredComponents.clear();
    }

    /**
     * 创建并初始化 Terminal
     */
    public static Terminal createTerminal() throws Exception {
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("stdout.encoding", "UTF-8");
        System.setProperty("stderr.encoding", "UTF-8");

        try {
            if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                Runtime.getRuntime().exec(new String[]{"cmd", "/c", "chcp", "65001"}).waitFor();
            }
        } catch (Exception ignored) {}

        System.setProperty("jline.terminal.ffm", "disabled");

        try {
            return TerminalBuilder.builder()
                .system(true)
                .dumb(false)
                .encoding(StandardCharsets.UTF_8)
                .build();
        } catch (Exception e) {
            System.err.println("Warning: " + e.getMessage());
            return TerminalBuilder.builder()
                .dumb(true)
                .encoding(StandardCharsets.UTF_8)
                .build();
        }
    }

    /**
     * 主运行循环
     */
    public void run() throws IOException {
        // 集成 ErrorHandler — 错误触发重绘，子类可通过 lastError 展示
        ErrorHandler.setListener((msg, ex) -> {
            lastError = msg;
            errorTimestamp = System.currentTimeMillis();
            dirty = true;
        });

        // 加载插件
        pluginManager = new PluginManager();
        pluginManager.loadPlugins();

        terminal.enterRawMode();
        try {
            terminal.echo(false);
        } catch (Exception ignored) {}

        // 注册 Shutdown Hook 作为最终保险，确保异常崩溃时光标仍能恢复
        final Thread mainThread = Thread.currentThread();
        Thread shutdownHook = new Thread(() -> {
            try {
                if (pluginManager != null) pluginManager.shutdownPlugins();
                System.out.print("\033[?25h\033[0m");
                System.out.flush();
                if (terminal != null) {
                    terminal.puts(InfoCmp.Capability.exit_ca_mode);
                    terminal.puts(InfoCmp.Capability.cursor_normal);
                    terminal.flush();
                }
            } catch (Exception ignored) {}
        });
        Runtime.getRuntime().addShutdownHook(shutdownHook);

        // 切换到备用屏幕缓冲区，避免闪烁和污染终端历史
        // 使用 JLine3 Capability，在 Windows 上会自动转为 Console API 调用
        // 初始化尺寸（进入备用屏幕前读取，避免 Windows 备用缓冲区尺寸不同）
        width = Math.max(80, terminal.getWidth());
        height = Math.max(24, terminal.getHeight());
        lastWidth = width;
        lastHeight = height;

        // 进入备用屏幕缓冲区
        terminal.puts(InfoCmp.Capability.enter_ca_mode);
        terminal.puts(InfoCmp.Capability.cursor_invisible);
        terminal.flush();

        // 子类初始化布局
        initLayout(width, height);
        renderScreen();

        try {
            while (running) {
                // 检测窗口大小变化
                int newWidth = Math.max(80, terminal.getWidth());
                int newHeight = Math.max(24, terminal.getHeight());
                if (newWidth != lastWidth || newHeight != lastHeight) {
                    width = newWidth;
                    height = newHeight;
                    lastWidth = width;
                    lastHeight = height;
                    initLayout(width, height);
                    lastFrame = null;
                    dirty = true;
                }

                if (reader.available() > 0) {
                    int key = reader.read();
                    if (key == -1) {
                        running = false;
                        break;
                    }
                    // 在分发前解析按键，避免 ESC 序列被误判为单独 ESC
                    try {
                        key = KeyResolver.resolveKey(key, reader);
                    } catch (IOException e) { /* 保留原始按键 */ }
                    // 全局快捷键（子类可覆盖 handleGlobalKey）
                    if (!handleGlobalKey(key)) {
                        dispatchKey(key);
                    }
                    dirty = true;
                } else {
                    // 动画更新（子类可在此驱动动画并调用 markDirty()）
                    onAnimationTick();
                    Thread.sleep(animationInterval);
                }

                // 只有脏标记为 true 时才重绘
                if (dirty) {
                    renderScreen();
                    dirty = false;
                }
            }
        } catch (InterruptedException e) {
            // ignore
        } finally {
            // 重置颜色属性并强制显示光标（ANSI 备用，弥补 Windows 上 cursor_normal 偶尔失效）
            terminal.writer().print("\033[0m\033[?25h");
            terminal.writer().flush();
            // 先退出备用屏幕缓冲区，再显示光标（顺序很重要）
            // 使用 JLine3 Capability，Windows 下通过 Console API 恢复光标，比原始 ANSI 更可靠
            terminal.puts(InfoCmp.Capability.exit_ca_mode);
            terminal.puts(InfoCmp.Capability.cursor_normal);
            terminal.flush();
            try {
                terminal.echo(true);
            } catch (Exception ignored) {}
        }
    }

    /**
     * 渲染屏幕（diff-based：只更新变化的行，避免全屏重绘导致抖动）
     */
    protected void renderScreen() {
        String content = render(width, height);
        String[] lines = content.split("\n", -1);

        // 将当前帧填充到统一宽度（超宽行截断）
        // overlay 行（含 moveTo 序列）原样保留不截断
        int frameLen = Math.max(height, lines.length);
        String[] frame = new String[frameLen];
        for (int i = 0; i < frameLen; i++) {
            if (i < lines.length) {
                String line = lines[i];
                // 超出屏幕高度且含光标定位序列的行 = overlay，原样保留
                boolean isOverlay = i >= height && line.contains("\033[") && line.contains("H");
                if (isOverlay) {
                    frame[i] = line;
                } else {
                    int dw = AnsiUtils.displayWidth(line);
                    if (dw < width) {
                        frame[i] = line + " ".repeat(width - dw);
                    } else if (dw > width) {
                        frame[i] = AnsiUtils.truncateToWidth(line, width);
                    } else {
                        frame[i] = line;
                    }
                }
            } else {
                frame[i] = " ".repeat(width);
            }
        }

        renderBuffer.setLength(0);
        StringBuilder sb = renderBuffer;
        sb.append(AnsiEscapes.HIDE_CURSOR);

        if (lastFrame == null) {
            // 首次渲染或 resize 后：全屏写入
            sb.append(AnsiEscapes.moveTo(1, 1));
            for (int i = 0; i < frame.length; i++) {
                sb.append(frame[i]);
                if (i < frame.length - 1) sb.append("\r\n");
            }
        } else {
            // 增量渲染：只更新变化的行
            int compareLen = Math.min(frame.length, lastFrame.length);
            for (int i = 0; i < compareLen; i++) {
                if (!frame[i].equals(lastFrame[i])) {
                    if (i < height) {
                        sb.append(AnsiEscapes.moveTo(1, i + 1));
                    }
                    sb.append(frame[i]);
                }
            }
            // 新增的行（overlay 出现时 frame 更长）
            for (int i = compareLen; i < frame.length; i++) {
                sb.append(frame[i]);
            }
        }

        lastFrame = frame;

        // 有内容才输出（HIDE_CURSOR 本身几个字节不影响）
        if (sb.length() > AnsiEscapes.HIDE_CURSOR.length()) {
            // 末尾再次隐藏光标，防止增量渲染后光标停在可见位置
            sb.append(AnsiEscapes.HIDE_CURSOR);
            terminal.writer().print(sb.toString());
            terminal.writer().flush();
        }
    }

    /**
     * 切换到下一个主题
     */
    protected void nextTheme() {
        currentTheme = currentTheme.next();
        colors = currentTheme.colors();
        // 自动传播主题到所有已注册组件
        for (var comp : registeredComponents) {
            comp.setTheme(colors);
        }
        onThemeChanged(colors);
        dirty = true;
        AppConfig.getInstance().setTheme(currentTheme.label());
        EventBus.getInstance().publish(new ThemeChangedEvent(currentTheme.label()));
    }

    /**
     * 切换到下一个边框风格
     */
    protected void nextBorderStyle() {
        currentBorderStyle = currentBorderStyle.next();
        borderChars = BorderChars.of(currentBorderStyle);
        // 自动传播边框风格到所有已注册组件
        for (var comp : registeredComponents) {
            comp.setBorderStyle(currentBorderStyle);
        }
        onBorderStyleChanged(currentBorderStyle);
        dirty = true;
        AppConfig.getInstance().setBorderStyle(currentBorderStyle.name());
        EventBus.getInstance().publish(new BorderStyleChangedEvent(currentBorderStyle.name()));
    }

    /**
     * 设置边框风格
     */
    protected void setBorderStyle(BorderStyle style) {
        this.currentBorderStyle = style;
        this.borderChars = BorderChars.of(style);
        for (var comp : registeredComponents) {
            comp.setBorderStyle(style);
        }
        onBorderStyleChanged(style);
        dirty = true;
    }

    /**
     * 标记需要重绘（子类在 onAnimationTick 中驱动动画时调用）
     */
    protected void markDirty() {
        dirty = true;
    }

    // ========== 子类必须实现 ==========

    /**
     * 初始化/重新初始化布局（窗口大小变化时调用）
     */
    protected abstract void initLayout(int width, int height);

    /**
     * 渲染完整界面内容
     * @return 渲染字符串
     */
    protected abstract String render(int width, int height);

    // ========== 子类可选覆盖 ==========

    /**
     * 全局快捷键处理（在焦点分发之前）
     * @return true 表示已消费，不再分发
     */
    protected boolean handleGlobalKey(int key) {
        // 默认全局快捷键（子类可覆盖以自定义行为）
        if (key == 'T' || key == 't') {
            nextTheme();
            return true;
        }
        if (key == 'B' || key == 'b') {
            nextBorderStyle();
            return true;
        }
        if (key == 'q' || key == 'Q') {
            stop();
            return true;
        }
        return false;
    }

    /**
     * 分发按键到焦点组件（子类覆盖以自定义分发逻辑）
     */
    protected void dispatchKey(int key) {
        focusManager.handleKey(key);
    }

    /**
     * 主题切换通知
     */
    protected void onThemeChanged(ThemeColors colors) {}

    /**
     * 边框风格切换通知
     */
    protected void onBorderStyleChanged(BorderStyle style) {}

    /**
     * 动画 tick（子类覆盖以驱动动画组件）
     */
    protected void onAnimationTick() {}

    /**
     * 停止运行
     */
    public void stop() {
        running = false;
    }
}
