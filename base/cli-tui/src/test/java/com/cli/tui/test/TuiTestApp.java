package com.cli.tui.test;

import com.cli.tui.TuiApp;

/**
 * 测试用 TuiApp — 无需真实终端即可测试
 * 提供渲染输出捕获和按键模拟
 */
public class TuiTestApp extends TuiApp {

    private String lastRenderOutput;
    private int terminalWidth = 80;
    private int terminalHeight = 24;

    public TuiTestApp() {
        super();
    }

    /** 设置模拟终端尺寸 */
    public void setTerminalSize(int width, int height) {
        this.terminalWidth = width;
        this.terminalHeight = height;
    }

    /** 获取最后一次渲染输出 */
    public String getLastRenderOutput() {
        return lastRenderOutput;
    }

    /** 模拟一次渲染周期 */
    public String doRender() {
        lastRenderOutput = render(terminalWidth, terminalHeight);
        return lastRenderOutput;
    }

    /** 模拟按键输入 */
    public void simulateKey(int key) {
        dispatchKey(key);
    }

    /** 断言渲染输出包含指定文本 */
    public void assertRenderContains(String expected) {
        if (lastRenderOutput == null) {
            doRender();
        }
        if (!lastRenderOutput.contains(expected)) {
            throw new AssertionError(
                "渲染输出不包含 '" + expected + "'"
            );
        }
    }

    /** 断言渲染输出行数 */
    public void assertRenderLineCount(int expected) {
        if (lastRenderOutput == null) {
            doRender();
        }
        long count = lastRenderOutput.chars().filter(c -> c == '\n').count() + 1;
        if (count != expected) {
            throw new AssertionError(
                String.format("渲染行数不匹配: 期望 %d, 实际 %d", expected, count)
            );
        }
    }

    @Override
    protected void initLayout(int w, int h) {
        // 测试用，空实现
    }

    @Override
    protected String render(int w, int h) {
        return ""; // 子类覆盖
    }
}
