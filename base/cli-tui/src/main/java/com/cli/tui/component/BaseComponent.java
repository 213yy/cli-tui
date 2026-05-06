package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.event.ComponentEvent;
import com.cli.tui.event.FocusChangedEvent;
import com.cli.tui.theme.BorderChars;
import com.cli.tui.theme.BorderStyle;
import com.cli.tui.theme.ThemeColors;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 组件基类
 * render() 为 final 模板方法，子类实现 doRender()
 */
public abstract class BaseComponent implements Component {

    protected int x = 0;
    protected int y = 0;
    protected int width = 0;
    protected int height = 0;
    protected boolean focused = false;
    protected String name;
    protected StringBuilder output = new StringBuilder();
    protected ThemeColors themeColors;
    protected BorderStyle borderStyle = BorderStyle.ASCII;
    protected BorderChars borderChars = BorderChars.of(BorderStyle.ASCII);

    // 组件级缓存
    private String cachedRender;
    private boolean dirty = true;

    // 组件事件监听器
    private final Map<Class<?>, List<Consumer<? extends ComponentEvent>>> eventListeners = new ConcurrentHashMap<>();

    protected static final String RESET = AnsiEscapes.RESET;
    protected static final String BOLD = AnsiEscapes.BOLD;
    protected static final String DIM = AnsiEscapes.DIM;

    protected BaseComponent(String name, int width, int height) {
        this.name = name;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public Position getPosition() {
        return new Position(x, y);
    }

    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
        fireEvent(new FocusChangedEvent(name, focused));
    }

    /** 调整组件尺寸 */
    public void resize(int w, int h) {
        this.width = w;
        this.height = h;
        markDirty();
    }

    // ========== 渲染缓存 ==========

    @Override
    public final String render() {
        if (!dirty && cachedRender != null) {
            return cachedRender;
        }
        cachedRender = doRender();
        dirty = false;
        return cachedRender;
    }

    /** 子类实现实际渲染逻辑 */
    protected abstract String doRender();

    /** 标记组件需要重新渲染 */
    public void markDirty() {
        dirty = true;
    }

    /** 设置主题颜色 */
    public void setTheme(ThemeColors colors) {
        this.themeColors = colors;
        markDirty();
    }

    /** 获取主题颜色 */
    public ThemeColors getTheme() {
        return themeColors;
    }

    /** 设置边框风格 */
    public void setBorderStyle(BorderStyle style) {
        this.borderStyle = style;
        this.borderChars = BorderChars.of(style);
        markDirty();
    }

    /** 获取当前边框风格 */
    public BorderStyle getBorderStyle() {
        return borderStyle;
    }

    /** 获取当前边框字符集 */
    public BorderChars getBorderChars() {
        return borderChars;
    }

    // ========== 组件事件 ==========

    /** 注册事件监听器 */
    @SuppressWarnings("unchecked")
    public <T extends ComponentEvent> void addEventListener(Class<T> eventType, Consumer<T> listener) {
        eventListeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    /** 移除事件监听器 */
    @SuppressWarnings("unchecked")
    public <T extends ComponentEvent> void removeEventListener(Class<T> eventType, Consumer<T> listener) {
        List<? extends Consumer<?>> listeners = eventListeners.get(eventType);
        if (listeners != null) {
            listeners.remove(listener);
        }
    }

    /** 触发事件 */
    @SuppressWarnings("unchecked")
    protected <T extends ComponentEvent> void fireEvent(T event) {
        List<? extends Consumer<?>> listeners = eventListeners.get(event.getClass());
        if (listeners != null) {
            for (Consumer<?> listener : listeners) {
                try {
                    ((Consumer<T>) listener).accept(event);
                } catch (Exception e) {
                    System.err.println("组件事件处理异常 [" + name + "]: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 移动光标到指定位置
     */
    protected void moveTo(int col, int row) {
        output.append(AnsiEscapes.moveTo(col, row));
    }

    /**
     * 清除当前行
     */
    protected void clearLine() {
        output.append(AnsiEscapes.CLEAR_LINE);
    }

    /**
     * 重置样式
     */
    protected String reset() {
        return RESET;
    }

    /**
     * 加粗文本
     */
    protected String bold(String text) {
        return BOLD + text + RESET;
    }

    /**
     * 居中文本（ANSI+CJK感知）
     */
    protected String center(String text, int width) {
        return AnsiUtils.centerText(text, width);
    }

    /**
     * 左对齐文本（ANSI+CJK感知）
     */
    protected String leftAlign(String text, int width) {
        return AnsiUtils.padRight(text, width);
    }

    /**
     * 右对齐文本（ANSI+CJK感知）
     */
    protected String rightAlign(String text, int width) {
        if (text == null) text = "";
        int dw = AnsiUtils.displayWidth(text);
        if (dw >= width) return AnsiUtils.truncateToWidth(text, width);
        return " ".repeat(width - dw) + text;
    }
}
