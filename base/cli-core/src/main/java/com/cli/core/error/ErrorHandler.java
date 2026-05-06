package com.cli.core.error;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * 统一错误处理 — 替代分散的 System.err.println 和空 catch
 * 支持错误恢复策略、错误历史、错误对话框
 */
public class ErrorHandler {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int MAX_HISTORY = 50;

    private static volatile ErrorHandlerListener listener;
    private static PrintStream errorStream = System.err;
    private static final List<ErrorEntry> errorHistory = new CopyOnWriteArrayList<>();
    private static final List<Function<ErrorContext, Boolean>> recoveryStrategies = new CopyOnWriteArrayList<>();

    private ErrorHandler() {}

    /** 设置错误监听器（TuiApp 状态栏集成） */
    public static void setListener(ErrorHandlerListener l) {
        listener = l;
    }

    /** 设置错误输出流（测试用） */
    public static void setErrorStream(PrintStream stream) {
        errorStream = stream;
    }

    /** 注册错误恢复策略 */
    public static void addRecoveryStrategy(Function<ErrorContext, Boolean> strategy) {
        recoveryStrategies.add(strategy);
    }

    /** 报告错误（带异常） */
    public static void report(String message, Throwable exception) {
        String fullMessage = formatMessage(message, exception);

        // 记录历史
        errorHistory.add(new ErrorEntry(message, exception, LocalDateTime.now()));
        if (errorHistory.size() > MAX_HISTORY) {
            errorHistory.remove(0);
        }

        // 尝试恢复
        ErrorContext ctx = new ErrorContext(message, exception);
        for (Function<ErrorContext, Boolean> strategy : recoveryStrategies) {
            try {
                if (strategy.apply(ctx)) {
                    return; // 恢复成功
                }
            } catch (Exception e) {
                // 恢复策略本身失败，继续下一个
            }
        }

        // 通知监听器（状态栏显示）
        ErrorHandlerListener l = listener;
        if (l != null) {
            l.onError(message, exception);
        }

        // 输出到错误流
        errorStream.println(fullMessage);
    }

    /** 报告错误（无异常） */
    public static void report(String message) {
        report(message, null);
    }

    /** 静默记录（不显示给用户，仅日志） */
    public static void log(String message, Throwable exception) {
        errorStream.println("[LOG] " + formatMessage(message, exception));
    }

    /** 获取错误历史 */
    public static List<ErrorEntry> getErrorHistory() {
        return List.copyOf(errorHistory);
    }

    /** 清空错误历史 */
    public static void clearHistory() {
        errorHistory.clear();
    }

    /** 最近一次错误 */
    public static ErrorEntry getLastError() {
        return errorHistory.isEmpty() ? null : errorHistory.get(errorHistory.size() - 1);
    }

    /** 生成错误对话框字符串（TUI 渲染用） */
    public static String renderErrorDialog(String title, String message, int width) {
        StringBuilder sb = new StringBuilder();
        String border = "─".repeat(width - 2);
        sb.append("┌").append(border).append("┐\n");
        sb.append("│ ").append(padRight(title, width - 4)).append(" │\n");
        sb.append("├").append(border).append("┤\n");

        // 自动换行
        for (String line : wrapText(message, width - 4)) {
            sb.append("│ ").append(padRight(line, width - 4)).append(" │\n");
        }

        sb.append("│ ").append(padRight("[Enter] 确认  [R] 重试  [I] 忽略", width - 4)).append(" │\n");
        sb.append("└").append(border).append("┘");
        return sb.toString();
    }

    /** 格式化错误消息 */
    private static String formatMessage(String message, Throwable exception) {
        String time = LocalDateTime.now().format(TIME_FMT);
        if (exception != null) {
            return "[" + time + "] " + message + ": " + exception.getMessage();
        }
        return "[" + time + "] " + message;
    }

    private static List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        while (text.length() > maxWidth) {
            int breakAt = text.lastIndexOf(' ', maxWidth);
            if (breakAt <= 0) breakAt = maxWidth;
            lines.add(text.substring(0, breakAt));
            text = text.substring(breakAt).trim();
        }
        if (!text.isEmpty()) lines.add(text);
        return lines;
    }

    private static String padRight(String s, int width) {
        if (s.length() >= width) return s.substring(0, width);
        return s + " ".repeat(width - s.length());
    }

    /** 错误记录 */
    public record ErrorEntry(String message, Throwable exception, LocalDateTime timestamp) {}

    /** 错误上下文（传递给恢复策略） */
    public record ErrorContext(String message, Throwable exception) {
        public boolean hasException() { return exception != null; }
        public String exceptionType() {
            return exception != null ? exception.getClass().getSimpleName() : "None";
        }
    }

    /** 错误监听器接口 */
    @FunctionalInterface
    public interface ErrorHandlerListener {
        void onError(String message, Throwable exception);
    }
}
