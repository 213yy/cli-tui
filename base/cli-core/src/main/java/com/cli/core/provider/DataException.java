package com.cli.core.provider;

/**
 * 数据操作异常 — 替代各 App 中的 IOException 直接抛出
 */
public class DataException extends Exception {

    private final String source;

    public DataException(String source, String message, Throwable cause) {
        super(message, cause);
        this.source = source;
    }

    public DataException(String source, String message) {
        super(message);
        this.source = source;
    }

    public String getSource() {
        return source;
    }
}
